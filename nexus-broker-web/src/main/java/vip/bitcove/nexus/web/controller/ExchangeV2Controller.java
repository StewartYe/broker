package vip.bitcove.nexus.web.controller;

import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import vip.bitcove.nexus.component.GaloisSystem;
import vip.bitcove.nexus.component.MetaWatchdog;
import vip.bitcove.nexus.core.dto.CoreExchangeFee;
import vip.bitcove.nexus.core.dto.CoreProvingPerfIndex;
import vip.bitcove.nexus.core.dto.Symbol;
import vip.bitcove.nexus.core.exception.CodeFormattedException;
import vip.bitcove.nexus.core.exception.ErrorMsg;
import vip.bitcove.nexus.web.cache.NewestTradesCacheImpl;
import vip.bitcove.nexus.web.data.ResponsePayload;
import vip.bitcove.nexus.web.data.po.SubmitOrderPO;
import vip.bitcove.nexus.web.data.po.openapi.DeleteOrderPO;
import vip.bitcove.nexus.web.data.vo.OrderVO;
import vip.bitcove.nexus.web.data.vo.TradeVO;
import vip.bitcove.nexus.web.service.ExchangeService;

import javax.servlet.http.HttpServletRequest;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

@Slf4j
@RestController
@RequestMapping("/v2")
public class ExchangeV2Controller extends BaseController {

    @Autowired
    ExchangeService exchangeService;

    @Autowired
    private GaloisSystem galoisSystem;

    @Autowired
    private MetaWatchdog watchdog;

    @Autowired
    NewestTradesCacheImpl newestTradesCache;


    @ApiOperation("挂单接口")
    @PostMapping("/order")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponsePayload<String> place(@RequestBody SubmitOrderPO po) {
        var id = exchangeService.place(po, tryGetUser(true).getPubkey());
        return ResponsePayload.ok(id);
    }


    @ApiOperation("撤单")
    @DeleteMapping("/order/{symbol}/{orderId}")
    public ResponsePayload<Void> cancel(@PathVariable("symbol") String symbol,
                                        @PathVariable("orderId") String orderId,
                                        HttpServletRequest request) {
        ResponsePayload<String> t = exchangeService.cancel(new DeleteOrderPO().setOrderId(orderId).setSymbol(symbol),
                tryGetUser(true).getPubkey(),
                request);
        if (t.getCode() == 200) {
            return ResponsePayload.ok(null);
        } else {
            return ResponsePayload.fail(t.getError(), t.getCode());
        }
    }

    @ApiOperation("一键撤单")
    @DeleteMapping("/order/{symbol}")
    public ResponsePayload<Void> onePressCancel(@PathVariable("symbol") String symbol,
                                                HttpServletRequest request) {
        exchangeService.onPressCancel(symbol,
                tryGetUser(true).getPubkey());
        return ResponsePayload.ok(null);
    }

    @ApiOperation("查询交易委托")
    @GetMapping("/order/{symbol}/{orderId}")
    public ResponsePayload<OrderVO> get(@PathVariable("symbol") String symbol,
                                        @PathVariable("orderId") String orderId) {
        return exchangeService.get(symbol, orderId, tryGetUser(true).getPubkey());
    }

    @GetMapping("/orders/{symbol}")
    @ApiOperation("分页委托")
    public ResponsePayload<List<OrderVO>> query(@PathVariable("symbol") String symbol,
                                                @RequestParam(value = "page", defaultValue = "0") String from,
                                                @RequestParam(value = "size", defaultValue = "10") int size,
                                                @RequestParam(value = "pending", defaultValue = "true") boolean pending) {
        return exchangeService.query(symbol, from, size, pending, tryGetUser(true).getPubkey());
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
            if (ppi.getProving_perf_index() < 2000) {
                ppi.setPpi_level(1);
            } else if (ppi.getProving_perf_index() < 4000) {
                ppi.setPpi_level(2);
            } else {
                ppi.setPpi_level(3);
            }
        } catch (Exception e) {
            ppi = new CoreProvingPerfIndex().setPpi_level(3).setProving_perf_index(0L);
        }
        return ResponsePayload.ok(ppi);
    }

    @GetMapping("core/scaninfo")
    public ResponsePayload<HashMap<String, Long>> getScanInfo() {
        var info = galoisSystem.getScanedInfo();
        return ResponsePayload.ok(info.toMap());
    }

    @GetMapping("/trades/{symbol}")
    public ResponsePayload<List<TradeVO>> findNewTrades(@PathVariable("symbol") String symbol) {
        Optional<Symbol> symbolOpt = watchdog.symbolbykey(symbol);
        if (symbolOpt.isEmpty()) {
            symbolOpt = watchdog.symbol(symbol);
        }
        Symbol s  = symbolOpt.orElseThrow(IllegalArgumentException::new);

        List<TradeVO> vos = newestTradesCache.getVos(s.name());
        Collections.reverse(vos);
        return ResponsePayload.ok(vos);
    }
}
