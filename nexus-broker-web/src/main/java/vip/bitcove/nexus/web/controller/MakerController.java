package vip.bitcove.nexus.web.controller;

import io.swagger.annotations.ApiOperation;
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
import vip.bitcove.nexus.web.data.po.maker.DeleteOrderPO;
import vip.bitcove.nexus.web.data.vo.OrderVO;
import vip.bitcove.nexus.web.data.vo.TradeVO;
import vip.bitcove.nexus.web.service.ExchangeService;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@RestController
@RequestMapping("maker")
public class MakerController extends BaseController{

    @Autowired
    private ExchangeService exchangeService;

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
       return exchangeService.place(po,tryGetUser(true).getPubkey());
    }

    @ApiOperation("撤单")
    @PostMapping("/order")
    public ResponsePayload<Void> cancel(DeleteOrderPO po,
                                        HttpServletRequest request) {

        return exchangeService.cancel(po, tryGetUser(true).getPubkey(), request);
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


}
