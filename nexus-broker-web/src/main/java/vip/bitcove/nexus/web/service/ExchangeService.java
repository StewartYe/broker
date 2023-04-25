package vip.bitcove.nexus.web.service;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import vip.bitcove.nexus.component.*;
import vip.bitcove.nexus.core.dto.*;
import vip.bitcove.nexus.core.exception.CodeFormattedException;
import vip.bitcove.nexus.core.exception.ErrorMsg;
import vip.bitcove.nexus.web.cache.NewestTradesCacheImpl;
import vip.bitcove.nexus.web.component.Blowfish;
import vip.bitcove.nexus.web.data.PredefineHeaders;
import vip.bitcove.nexus.web.data.ResponsePayload;
import vip.bitcove.nexus.web.data.po.SubmitOrderPO;
import vip.bitcove.nexus.web.data.po.openapi.DeleteOrderPO;
import vip.bitcove.nexus.web.data.vo.AccountVO;
import vip.bitcove.nexus.web.data.vo.OrderVO;
import vip.bitcove.nexus.web.data.vo.StickVo;
import vip.bitcove.nexus.web.data.vo.TradeVO;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Component
@Slf4j
public class ExchangeService {

    private final static String DEFAULT_SIGNATURE = "169d796416023558ef5c2580ef38c1c4f43f3c06f76ceab2412e6fc5d486a36eb0a9cb808dd4eb72f6264b4113c1a722479be205edc84d6ac5403d33d09b0087";
    @Autowired
    private Orders orders;

    @Autowired
    private Accounts accounts;

    @Autowired
    private ClearingService clearingService;

    @Autowired
    private MetaWatchdog watchdog;

    @Autowired
    NewestTradesCacheImpl newestTradesCache;

    @Autowired
    private Blowfish blowfish;

    @Autowired
    Markets markets;

    @Autowired
    private RedisTemplate<String, String> redis;

    public ResponsePayload<List<AccountVO>> queryExAccountList(String pubkey) {
        var currencies = watchdog.currencies();
        var balances = accounts.retrieveAll(pubkey);
        return ResponsePayload.ok(currencies.stream()
                .map(c -> AccountVO.from(balances.getOrDefault(c.getId(), new CoreBalance()), c))
                .collect(Collectors.toList()));
    }

    public ResponsePayload<List<Market>> getMarketInfo() {

        var sticks = markets.getDailyIndex();
        List<Market> vos = new LinkedList<>();
        sticks.values().forEach(i -> {
            Symbol symbol = watchdog.symbol(i.getBase(), i.getQuote())
                    .orElseThrow(() -> new CodeFormattedException(ErrorMsg.SYMBOL_NOT_OPENING));
            Market vo = Market.valueOf(i, symbol);
            vo.setSymbol(symbol.name());
            vos.add(vo);
        });

        return ResponsePayload.ok(vos);
    }

    public ResponsePayload<List<Market>> getMarketInfo1() {

        var sticks = markets.getDailyIndex();
        List<Market> vos = new LinkedList<>();
        sticks.values().forEach(i -> {
            Symbol symbol = watchdog.symbol(i.getBase(), i.getQuote())
                    .orElseThrow(() -> new CodeFormattedException(ErrorMsg.SYMBOL_NOT_OPENING));
            Market vo = Market.valueOf(i, symbol);
            vo.setSymbol(symbol.key());
            vos.add(vo);
        });

        return ResponsePayload.ok(vos);
    }

    public String place(SubmitOrderPO po, String userPubkey) {

        Symbol symbol = watchdog.symbol(po.getSymbol())
                .filter(Symbol::getOpenning)
                .orElseThrow(() -> new CodeFormattedException(ErrorMsg.SYMBOL_NOT_OPENING));
        po.check(symbol);
        OrderType type = OrderType.from(po.getType())
                .orElseThrow(() -> new CodeFormattedException(ErrorMsg.ORDER_TYPE_ERROR));
        var needCheck = type == OrderType.ASK_LIMIT ? symbol.getBase() : symbol.getQuote();
        var freezed = type == OrderType.ASK_LIMIT ? po.getAmount() : po.getPrice().multiply(po.getAmount());
        try {
            boolean ge = accounts.retrieve(userPubkey, needCheck)
                    .thenApply(b -> b.getAvailable().compareTo(freezed) >= 0)
                    .get();
            if (!ge) {
                throw new CodeFormattedException(ErrorMsg.BALANCE_LACKING);
            }
        } catch (InterruptedException | ExecutionException ignore) {
        }
        Command command = Command.buildOrder(
                type,
                userPubkey,
                symbol,
                po.getPrice(),
                po.getAmount(),
                po.getSignature(),
                po.getNonce()).orElseThrow(() -> new CodeFormattedException(ErrorMsg.ORDER_TYPE_ERROR));
        Pair<PersistentOrder, Sequence> pair = orders.place(command);
        Long orderId = pair.getFirst().getId();
        return blowfish.encryptLong(orderId);
    }

    public ResponsePayload<String> cancel(DeleteOrderPO po,
                                          String userPubkey,
                                          HttpServletRequest request) {
        String signature = request.getHeader(PredefineHeaders.Signature.getHeader());
        if (StringUtils.isEmpty(signature)) {
            signature = DEFAULT_SIGNATURE;
        }
        String nonce = request.getHeader(PredefineHeaders.Nonce.getHeader());
        nonce = nonce == null ? "0" : nonce;
        Symbol s = watchdog.symbol(po.getSymbol())
                .orElseThrow(() -> new CodeFormattedException(ErrorMsg.SYMBOL_NOT_OPENING));
        cancel(blowfish.decryptToLong(po.getOrderId()), userPubkey, s, signature, nonce);
        return ResponsePayload.ok("OK");
    }

    public ResponsePayload<String> cancel(String[] ids,
                                          String symbol,
                                          String userPubkey,
                                          HttpServletRequest request) {
        String signature = request.getHeader(PredefineHeaders.Signature.getHeader());
        if (StringUtils.isEmpty(signature)) {
            signature = DEFAULT_SIGNATURE;
        }
        String nonce = request.getHeader(PredefineHeaders.Nonce.getHeader());
        nonce = nonce == null ? "0" : nonce;
        Symbol s = watchdog.symbol(symbol)
                .orElseThrow(() -> new CodeFormattedException(ErrorMsg.SYMBOL_NOT_OPENING));
        for (String id : ids) {
            try {
                cancel(blowfish.decryptToLong(id.trim()), userPubkey, s, signature, nonce);
            } catch (Exception e) {
                log.error("批量撤单失败", e.getMessage());
            }
        }
        return ResponsePayload.ok("OK");
    }

    public void cancel(Long orderId,
                       String userPubkey,
                       Symbol symbol,
                       String signature,
                       String nonce
    ) {

        Command command = Command.buildCancelOrder(orderId, userPubkey, symbol, signature, Integer.valueOf(nonce));
        orders.cancel(command);
    }

    public ResponsePayload<OrderVO> get(String symbol,
                                        String orderId,
                                        String userPubkey) {
        Symbol s = watchdog.symbol(symbol)
                .orElseThrow(() -> new CodeFormattedException(ErrorMsg.SYMBOL_NOT_OPENING));
        PersistentOrder order = orders.find(s, blowfish.decryptToLong(orderId))
                .filter(o -> Objects.equals(o.getUserId(), userPubkey))
                .orElseThrow(() -> new CodeFormattedException(ErrorMsg.PERMIT_DENY));
        var vo = OrderVO.valueOf(order, s);
        var detail = getTrades(orderId, s);
        vo.setOrderId(blowfish.encryptLong(order.getId()));
        vo.setTrades(detail.stream().filter(t -> t.getStatus() == OrderStatus.FILLED.getCode()
                || t.getStatus() == OrderStatus.CONDITIONAL_CANCELED.getCode()
                || t.getStatus() == OrderStatus.PARTIAL_FILLED.getCode()).map(d -> new TradeVO(d, s)).collect(Collectors.toList()));
        return ResponsePayload.ok(vo);
    }

    public List<ClearingResult> getTrades(String orderIdStr, Symbol symbol) {
        Long orderId = blowfish.decryptToLong(orderIdStr);
        List<ClearingResult> results = new ArrayList<>();
        var detail = clearingService.queryByOrderId(symbol, orderId);

        for (ClearingResult cr : detail) {
            if (cr.getRole() == Role.MAKER.getCode()) {
                results.add(cr);
            } else {
                if (cr.getStatus() == OrderStatus.FILLED.getCode()
                        || cr.getStatus() == OrderStatus.CONDITIONAL_CANCELED.getCode()
                        || cr.getStatus() == OrderStatus.PARTIAL_FILLED.getCode()) {
                    var makers = clearingService.queryByEventId(symbol, cr.getEventId());
                    makers.remove(makers.size() - 1);
                    results.addAll(makers);
                }

            }
        }
        return results;
    }


    public void onPressCancel(String symbol, String userId) {

        Symbol s = watchdog.symbol(symbol).orElseThrow(() -> new CodeFormattedException(ErrorMsg.SYMBOL_NOT_OPENING));
        var orders = this.orders.findActiveOrdersBySymbol(s, userId);
        orders.forEach(o -> {
            try {
                cancel(o.getId(), userId, s, DEFAULT_SIGNATURE, "0");
            } catch (Exception e) {
                log.error("批量撤单错误", e);
            }
        });

    }

    public ResponsePayload<List<OrderVO>> query(String symbol,
                                                String from1,
                                                int size,
                                                boolean pending,
                                                String userPubkey) {
        if (size > 500) {
            return ResponsePayload.fail("the page size can't be greater than 500", 400);
        }
        long from = 0L;
        if ("0".equals(from1)) {
            from = Long.MAX_VALUE;
        } else {
            from = blowfish.decryptToLong(from1);
        }
        Symbol s = watchdog.symbol(symbol).orElseThrow(() -> new CodeFormattedException(ErrorMsg.SYMBOL_NOT_OPENING));
        List<PersistentOrder> orders;
        if (pending) {
            orders = this.orders.findActive(s, userPubkey, from, size);
        } else {
            orders = this.orders.findAll(s, userPubkey, from, size);
        }
        var r = orders.stream()
                .map(o -> OrderVO.valueOf(o, s).setOrderId(blowfish.encryptLong(o.getId())))
                .collect(Collectors.toList());
        return ResponsePayload.ok(r);
    }

    public ResponsePayload<Depth> depth(String symbol) {
        Symbol symbolObject = watchdog.symbol(symbol).orElseThrow(() -> new CodeFormattedException(ErrorMsg.SYMBOL_NOT_OPENING));
        String s = redis.opsForValue().get(String.format(Constants.DEPTH_PREFIX, symbolObject.key()));
        Depth depth = new Depth();
        if (!ObjectUtils.isEmpty(s)) {
            depth = JSONObject.parseObject(s, Depth.class);
        }
        return ResponsePayload.ok(depth);
    }

    public ResponsePayload<List<StickVo>> kline(String sym, String scale) {
        var symbol = watchdog.symbol(sym).orElseThrow(IllegalArgumentException::new);
        var history = markets.getSticks(symbol.key(), Scale.valueOf(scale.toUpperCase()));
        var vos = history.stream().map(h -> StickVo.from(h, watchdog)).collect(Collectors.toList());
        return ResponsePayload.ok(vos);
    }
}
