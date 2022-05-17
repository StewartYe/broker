package vip.bitcove.nexus.web.controller;

import net.bytebuddy.utility.RandomString;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import vip.bitcove.nexus.component.Markets;
import vip.bitcove.nexus.component.MetaWatchdog;
import vip.bitcove.nexus.core.dto.Exchanger;
import vip.bitcove.nexus.core.exception.CodeFormattedException;
import vip.bitcove.nexus.core.exception.ErrorMsg;
import vip.bitcove.nexus.dao.repository.ExchangerRepository;
import vip.bitcove.nexus.dao.repository.MakerRepository;
import vip.bitcove.nexus.dao.repository.SysCurrentStateRepository;
import vip.bitcove.nexus.web.component.Credentials;
import vip.bitcove.nexus.web.component.Sr25519;
import vip.bitcove.nexus.web.data.PredefineHeaders;
import vip.bitcove.nexus.web.data.ResponsePayload;
import vip.bitcove.nexus.web.data.po.SignPO;
import vip.bitcove.nexus.web.data.vo.CurrencyVO;
import vip.bitcove.nexus.core.dto.Market;
import vip.bitcove.nexus.web.data.vo.SymbolVO;
import vip.bitcove.nexus.web.service.ExchangeService;

import javax.servlet.http.HttpServletRequest;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/v2")
public class MetaV2Controller extends BaseController {

    @Autowired
    MetaWatchdog watchdog;

    @Autowired
    Credentials credentials;

    @Autowired
    SysCurrentStateRepository sysCurrentStateRepository;

    @Autowired
    Markets markets;

    @Autowired
    ExchangerRepository exchangerRepository;

    @Autowired
    ExchangeService exchangeService;

    @GetMapping("/ex_secret")
    public ResponsePayload<Exchanger> getSecretKey() {
        var u = tryGetUser(true);
        var exc = exchangerRepository.findByAddress(u.getPubkey());
        return ResponsePayload.ok(exc);
    }

    @PostMapping("/ex_secret")
    public ResponsePayload<String> generateSecretKey(@RequestBody SignPO po) {

        String nonce = credentials.consume(po.getNonce())
                .orElseThrow(() -> new CodeFormattedException(ErrorMsg.SIGNATURE_CHECK_ERROR));
        nonce = String.format("<Bytes>%s</Bytes>", nonce);
        if (!Sr25519.verifyIdentity(po.getSignature(), po.getPubkey(), nonce)) {
            throw new CodeFormattedException(ErrorMsg.AUTH_FAILED);
        }
        var exchaner = exchangerRepository.findByAddress(po.getPubkey());
        if( exchaner ==  null) {
            exchaner = new Exchanger().setAddress(po.getPubkey());
        }
        exchaner.setAppSecret(RandomString.make(16));
        Calendar cld= Calendar.getInstance();
        cld.setTime(new Date());
        cld.add(Calendar.MONTH, 1);
        exchaner.setExpireAt(cld.getTime());
        exchangerRepository.save(exchaner);
        return ResponsePayload.ok(exchaner.getAppSecret());
    }

    @GetMapping("/symbols")
    public ResponsePayload<List<SymbolVO>> findSymbolList() {
        return ResponsePayload.ok(watchdog.symbols().stream()
                .map(SymbolVO::from).collect(Collectors.toList()));
    }

    @GetMapping("/currencies")
    public ResponsePayload<List<CurrencyVO>> getAllCurrency() {
        return ResponsePayload.ok(watchdog.currencies().stream()
                .map(CurrencyVO::from).collect(Collectors.toList()));
    }

    @PostMapping("/nonce")
    public ResponsePayload<String> genNonce() {
        return ResponsePayload.ok(credentials.nonce());
    }

    @PostMapping("/token")
    public ResponsePayload<String> submitSignature(@RequestBody SignPO po) {
        String nonce = credentials.consume(po.getNonce())
                .orElseThrow(() -> new CodeFormattedException(ErrorMsg.SIGNATURE_CHECK_ERROR));
        nonce = String.format("<Bytes>%s</Bytes>", nonce);
        if (!Sr25519.verifyIdentity(po.getSignature(), po.getPubkey(), nonce)) {
            throw new CodeFormattedException(ErrorMsg.AUTH_FAILED);
        }
        return ResponsePayload.ok(credentials.initToken(po.getPubkey()));
    }

    @DeleteMapping("/token")
    public ResponsePayload dropToken(HttpServletRequest request) {
        String token = request.getHeader(PredefineHeaders.Token.getHeader());
        credentials.remove(token);
        return ResponsePayload.ok(null);
    }

    @GetMapping("/market")
    public ResponsePayload<List<Market>> getMarketInfo() {
        return exchangeService.getMarketInfo();
    }

    @GetMapping("/dominator")
    public ResponsePayload<String> dominator() {

        var state = sysCurrentStateRepository.findByKey("dominator_address");
        if (state == null) {
            return ResponsePayload.ok("");
        }
        return ResponsePayload.ok(state.getValue());

    }
}
