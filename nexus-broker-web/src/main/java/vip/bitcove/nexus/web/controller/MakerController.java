package vip.bitcove.nexus.web.controller;

import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import vip.bitcove.nexus.component.MetaWatchdog;
import vip.bitcove.nexus.core.dto.Depth;
import vip.bitcove.nexus.core.exception.CodeFormattedException;
import vip.bitcove.nexus.core.exception.ErrorMsg;
import vip.bitcove.nexus.web.component.Credentials;
import vip.bitcove.nexus.web.component.Sr25519;
import vip.bitcove.nexus.web.data.ResponsePayload;
import vip.bitcove.nexus.web.data.po.SignPO;
import vip.bitcove.nexus.web.data.po.maker.DeleteOrderPO;
import vip.bitcove.nexus.web.data.po.maker.MakerSubmitOrderPO;
import vip.bitcove.nexus.web.data.vo.AccountVO;
import vip.bitcove.nexus.web.data.vo.OrderVO;
import vip.bitcove.nexus.web.data.vo.StickVo;
import vip.bitcove.nexus.web.data.vo.SymbolVO;
import vip.bitcove.nexus.web.service.ExchangeService;

import javax.servlet.http.HttpServletRequest;
import java.lang.annotation.Repeatable;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping({"maker", "api", "v3"})
@Slf4j
public class MakerController extends BaseController {

    @Autowired
    private ExchangeService exchangeService;

    @Autowired
    Credentials credentials;

    @Autowired
    private MetaWatchdog watchdog;

    @ApiOperation("挂单接口")
    @PostMapping("/order")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponsePayload<String> place(@RequestBody MakerSubmitOrderPO po) {
        var id = exchangeService.place(po.toSubmitOrderPO(), tryGetUser(true).getPubkey());
        return ResponsePayload.ok(id);
    }

    @ApiOperation("批量撤单")
    @DeleteMapping("/orders/{symbol}/{orderIds}")
    public ResponsePayload<Void> batchCancel(@PathVariable("symbol") String symbol,
                                             @PathVariable("orderIds") String orderId,
                                             HttpServletRequest request) {
        String[] ids = orderId.split("|");
        String pubkey = tryGetUser(true).getPubkey();
        exchangeService.cancel(ids,symbol,pubkey,request);
        return ResponsePayload.ok(null);
    }

    @ApiOperation("批量挂单接口")
    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponsePayload<List<String>> batchPlace(@RequestBody List<MakerSubmitOrderPO> po) {
        List<String> res = new LinkedList<>();
        var pubkey = tryGetUser(true).getPubkey();
        po.forEach(p ->{
            try {
                var id = exchangeService.place(p.toSubmitOrderPO(), pubkey);
                res.add(id);
            }catch (Exception e)
            {
                log.error("批量挂单失败", e);
            }
        });
        return ResponsePayload.ok(res);
    }

    @ApiOperation("撤单")
    @DeleteMapping("/order/{symbol}/{orderId}")
    public ResponsePayload<Void> cancel(@PathVariable("symbol") String symbol,
                                        @PathVariable("orderId") String orderId,
                                        HttpServletRequest request) {
        return exchangeService.cancel(new DeleteOrderPO().setOrderId(orderId).setSymbol(symbol),
                tryGetUser(true).getPubkey(),
                request);
    }

    @PostMapping("/nonce")
    public ResponsePayload<String> genNonce() {
        return ResponsePayload.ok(credentials.nonce());
    }

    @PostMapping("/token")
    public ResponsePayload<String> submitSignature(@RequestBody SignPO po) {
        String nonce = credentials.consume(po.getNonce())
                .orElseThrow(() -> new CodeFormattedException(ErrorMsg.SIGNATURE_CHECK_ERROR));
        if (!Sr25519.verifyIdentity(po.getSignature(), po.getPubkey(), nonce)) {
            throw new CodeFormattedException(ErrorMsg.AUTH_FAILED);
        }
        return ResponsePayload.ok(credentials.initToken(po.getPubkey()));
    }


    @ApiOperation("查询交易委托")
    @GetMapping("/order/{symbol}/{orderId}")
    public ResponsePayload<OrderVO> get(@PathVariable("symbol") String symbol,
                                        @PathVariable("orderId") String orderId) {
        String pubkey = tryGetUser(true).getPubkey();
        return exchangeService.get(symbol, orderId, pubkey);
    }

    @GetMapping("/orders/{symbol}/{page}/{size}/{pending}")
    @ApiOperation("分页委托")
    public ResponsePayload<List<OrderVO>> query(@PathVariable("symbol") String symbol,
                                                @PathVariable(value = "page") long from,
                                                @PathVariable(value = "size") int size,
                                                @PathVariable(value = "pending") boolean pending) {
        String pubkey = tryGetUser(true).getPubkey();
        return exchangeService.query(symbol, from, size, pending, pubkey);
    }

    @GetMapping("/orders/{symbol}")
    @ApiOperation("分页委托")
    public ResponsePayload<List<OrderVO>> query1(@PathVariable("symbol") String symbol,
                                                @RequestParam(value = "page") long from,
                                                @RequestParam(value = "size") int size,
                                                @RequestParam(value = "pending") boolean pending) {
        String pubkey = tryGetUser(true).getPubkey();
        return exchangeService.query(symbol, from, size, pending, pubkey);
    }

    @GetMapping("/balances")
    @ApiOperation("列出用户所有的交易账户信息")
    public ResponsePayload<List<AccountVO>> queryExAccountList() {
        return exchangeService.queryExAccountList(tryGetUser(true).getPubkey());
    }

    @GetMapping("/kline/{symbol}/{scale}")
    public ResponsePayload<List<StickVo>> getMarketInfo(@PathVariable("symbol") String symbol,
                                                        @PathVariable("scale") String scale) {
        return exchangeService.kline(symbol, scale);
    }

    @GetMapping("/depth/{symbol}")
    public ResponsePayload<Depth> depth(@PathVariable("symbol") String symbol) {
        return exchangeService.depth(symbol);
    }

    @GetMapping("/symbols")
    public ResponsePayload<List<SymbolVO>> findSymbolList() {
        return ResponsePayload.ok(watchdog.symbols().stream()
                .map(SymbolVO::from).collect(Collectors.toList()));
    }
}
