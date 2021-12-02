package vip.bitcove.nexus.web.controller;

import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.util.Pair;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import vip.bitcove.nexus.component.*;
import vip.bitcove.nexus.core.dto.*;
import vip.bitcove.nexus.core.exception.CodeFormattedException;
import vip.bitcove.nexus.core.exception.ErrorMsg;
import vip.bitcove.nexus.web.cache.NewestTradesCacheImpl;
import vip.bitcove.nexus.web.component.Blowfish;
import vip.bitcove.nexus.web.data.PredefineHeaders;
import vip.bitcove.nexus.web.data.ResponsePayload;
import vip.bitcove.nexus.web.data.po.SubmitOrderPO;
import vip.bitcove.nexus.web.data.vo.OrderVO;
import vip.bitcove.nexus.web.data.vo.TradeVO;

import javax.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/v2")
public class ExchangeV2Controller extends BaseController {

    @Autowired
    private Orders orders;

    @Autowired
    private Accounts accounts;

    @Autowired
    private GaloisSystem galoisSystem;

    @Autowired
    private ClearingService clearingService;

    @Autowired
    private MetaWatchdog watchdog;

    @Autowired
    NewestTradesCacheImpl newestTradesCache;

    @Autowired
    private Blowfish blowfish;

    @ApiOperation("挂单接口")
    @PostMapping("/order")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponsePayload<String> place(@RequestBody SubmitOrderPO po) {
        po.check();
        Symbol symbol = watchdog.symbol(po.getSymbol())
                .filter(Symbol::getOpenning)
                .orElseThrow(() -> new CodeFormattedException(ErrorMsg.SYMBOL_NOT_OPENING));
        OrderType type = OrderType.from(po.getType())
                .orElseThrow(() -> new CodeFormattedException(ErrorMsg.ORDER_TYPE_ERROR));
        var needCheck = type == OrderType.ASK_LIMIT ? symbol.getBase() : symbol.getQuote();
        var freezed = type == OrderType.ASK_LIMIT ? po.getAmount() : po.getPrice().multiply(po.getAmount());
        try {
            boolean ge = accounts.retrieve(tryGetUser(true).getPubkey(), needCheck)
                    .thenApply(b -> b.getAvailable().compareTo(freezed) >= 0)
                    .get();
            if (!ge) {
                throw new CodeFormattedException(ErrorMsg.BALANCE_LACKING);
            }
        } catch (InterruptedException | ExecutionException ignore) {
        }
        Command command = Command.buildOrder(
                type,
                tryGetUser(true).getPubkey(),
                symbol,
                po.getPrice(),
                po.getAmount(),
                po.getSignature(),
                po.getNonce()).orElseThrow(() -> new CodeFormattedException(ErrorMsg.ORDER_TYPE_ERROR));
        Pair<PersistentOrder, Sequence> pair = orders.place(command);
        Long orderId = pair.getFirst().getId();
        return ResponsePayload.ok(blowfish.encryptLong(orderId));
    }

    @ApiOperation("撤单")
    @DeleteMapping("/order/{symbol}/{orderId}")
    public ResponsePayload<Void> cancel(@PathVariable("symbol") String symbol,
                                        @PathVariable("orderId") String orderId,
                                        HttpServletRequest request) {
        String signature = request.getHeader(PredefineHeaders.Signature.getHeader());
        String nonce = request.getHeader(PredefineHeaders.Nonce.getHeader());

        Symbol s = watchdog.symbol(symbol)
                .orElseThrow(() -> new CodeFormattedException(ErrorMsg.SYMBOL_NOT_OPENING));
        Command command = Command.buildCancelOrder(blowfish.decryptToLong(orderId), tryGetUser(true).getPubkey(), s,signature, Integer.valueOf(nonce));
        orders.cancel(command);
        return ResponsePayload.ok(null);
    }

    @ApiOperation("查询交易委托")
    @GetMapping("/order/{symbol}/{orderId}")
    public ResponsePayload<OrderVO> get(@PathVariable("symbol") String symbol,
                                        @PathVariable("orderId") String orderId) {
        Symbol s = watchdog.symbol(symbol)
                .orElseThrow(() -> new CodeFormattedException(ErrorMsg.SYMBOL_NOT_OPENING));
        PersistentOrder order = orders.find(s, blowfish.decryptToLong(orderId))
                .filter(o -> Objects.equals(o.getUserId(), tryGetUser(true).getPubkey()))
                .orElseThrow(() -> new CodeFormattedException(ErrorMsg.PERMIT_DENY));
        var vo = OrderVO.valueOf(order,s);
        var detail = clearingService.queryByOrderId(s, order.getId());
        vo.setOrderId(blowfish.encryptLong(order.getId()));
        vo.setTrades(detail.stream().filter(t->t.getStatus() == OrderStatus.FILLED.getCode() || t.getStatus() == OrderStatus.PARTIAL_FILLED.getCode() ).map(d -> new TradeVO(d, s)).collect(Collectors.toList()));
        return ResponsePayload.ok(vo);
    }

    @GetMapping("/orders/{symbol}")
    @ApiOperation("分页委托")
    public ResponsePayload<List<OrderVO>> query(@PathVariable("symbol") String symbol,
                                                @RequestParam(value = "page", defaultValue = "0") long from,
                                                @RequestParam(value = "size", defaultValue = "10") int size,
                                                @RequestParam(value = "pending", defaultValue = "true") boolean pending) {
        from = from == 0 ? Long.MAX_VALUE : from;
        Symbol s = watchdog.symbol(symbol).orElseThrow(() -> new CodeFormattedException(ErrorMsg.SYMBOL_NOT_OPENING));
        List<PersistentOrder> orders;
        if (pending) {
            orders = this.orders.findActive(s, tryGetUser(true).getPubkey(), from, size);
        } else {
            orders = this.orders.findAll(s, tryGetUser(true).getPubkey(), from, size);
        }
        var r = orders.stream()
                .map(o -> OrderVO.valueOf(o, s).setOrderId(blowfish.encryptLong(o.getId())))
                .collect(Collectors.toList());
        return ResponsePayload.ok(r);
    }

    @GetMapping("core/echange-fee/{symbol}")
    public ResponsePayload<CoreExchangeFee> queryCoreExchangeFee(@PathVariable("symbol") String symbol) {
        Symbol s = watchdog.symbol(symbol).orElseThrow(() -> new CodeFormattedException(ErrorMsg.SYMBOL_NOT_OPENING));
        return ResponsePayload.ok(galoisSystem.getExchangeFee(s.getBase(), s.getQuote()));
    }

    @GetMapping("core/ppi")
    public ResponsePayload<CoreProvingPerfIndex> getPPI() {
        CoreProvingPerfIndex ppi = galoisSystem.getPPI();
        try {
            if(ppi.getProving_perf_index() <2000) {
                ppi.setPpi_level(1);
            }else if(ppi.getProving_perf_index()<4000){
                ppi.setPpi_level(2);
            }else {
                ppi.setPpi_level(3);
            }
        }catch (Exception e) {
            ppi = new CoreProvingPerfIndex().setPpi_level(3).setProving_perf_index(0L);
        }
        return ResponsePayload.ok(ppi);
    }

    @GetMapping("/trades/{symbol}")
    public ResponsePayload<List<TradeVO>> findNewTrades(@PathVariable("symbol") String symbol) {
        List<TradeVO> vos = newestTradesCache.getVos(symbol);
        Collections.reverse(vos);
        return ResponsePayload.ok(vos);
    }
}
