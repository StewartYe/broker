package vip.bitcove.nexus.web.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.bitcove.nexus.web.data.vo.CurrencyVO;
import vip.bitcove.nexus.web.data.ResponsePayload;
import vip.bitcove.nexus.web.data.vo.SymbolVO;
import vip.bitcove.nexus.component.MetaWatchdog;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/v2")
public class MetaV2Controller extends BaseController {

    @Autowired
    MetaWatchdog watchdog;

    @GetMapping("/symbols")
    public ResponsePayload<List<SymbolVO>> findSymbolList() {
        return ResponsePayload.ok(watchdog.symbols().values().stream().map(SymbolVO::from).collect(Collectors.toList()));
    }

    @GetMapping("/currencies")
    public ResponsePayload<List<CurrencyVO>> getAllCurrency() {
        return ResponsePayload.ok(watchdog.currencies().values().stream().map(CurrencyVO::from).collect(Collectors.toList()));
    }
}
