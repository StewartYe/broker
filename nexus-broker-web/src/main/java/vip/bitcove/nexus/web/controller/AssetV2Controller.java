package vip.bitcove.nexus.web.controller;

import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.bitcove.nexus.web.data.ResponsePayload;
import vip.bitcove.nexus.web.data.vo.AccountVO;
import vip.bitcove.nexus.web.service.ExchangeService;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/v2")
public class AssetV2Controller extends BaseController {

    @Autowired
    private ExchangeService exchangeService;

    @GetMapping("/balances")
    @ApiOperation("列出用户所有的交易账户信息")
    public ResponsePayload<List<AccountVO>> queryExAccountList() {
        return exchangeService.queryExAccountList(tryGetUser(true).getPubkey());
    }
}
