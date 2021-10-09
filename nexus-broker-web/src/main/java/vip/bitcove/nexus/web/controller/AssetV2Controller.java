package vip.bitcove.nexus.web.controller;

import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.bitcove.nexus.component.Accounts;
import vip.bitcove.nexus.component.MetaWatchdog;
import vip.bitcove.nexus.web.data.ResponsePayload;
import vip.bitcove.nexus.web.data.vo.AccountVO;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@RestController
@RequestMapping("/v2")
public class AssetV2Controller extends BaseController {

    @Autowired
    private Accounts accounts;

    @Autowired
    private MetaWatchdog watchdog;

    @GetMapping("/balances")
    @ApiOperation("列出用户所有的交易账户信息")
    public ResponsePayload<List<AccountVO>> queryExAccountList() {
        var currencies = watchdog.currencies();
        return ResponsePayload.ok(accounts.retrieveAll(tryGetUser().getPubkey())
                .entrySet()
                .stream()
                .filter(entry -> currencies.containsKey(entry.getKey()))
                .map(entry -> AccountVO.from(entry.getValue(), currencies.get(entry.getKey())))
                .collect(Collectors.toList()));
    }
}
