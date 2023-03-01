package vip.bitcove.nexus.web.controller;

import lombok.extern.slf4j.Slf4j;
import net.bytebuddy.utility.RandomString;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.*;
import vip.bitcove.nexus.component.Markets;
import vip.bitcove.nexus.component.MetaWatchdog;
import vip.bitcove.nexus.core.dto.Market;
import vip.bitcove.nexus.core.dto.OpenApiSecret;
import vip.bitcove.nexus.core.exception.CodeFormattedException;
import vip.bitcove.nexus.core.exception.ErrorMsg;
import vip.bitcove.nexus.dao.repository.InviterRepository;
import vip.bitcove.nexus.dao.repository.OpenApiSecretRepository;
import vip.bitcove.nexus.dao.repository.SysCurrentStateRepository;
import vip.bitcove.nexus.web.component.AddressConvertor;
import vip.bitcove.nexus.web.component.Credentials;
import vip.bitcove.nexus.web.component.ECDSA;
import vip.bitcove.nexus.web.component.Sr25519;
import vip.bitcove.nexus.web.data.PredefineHeaders;
import vip.bitcove.nexus.web.data.ResponsePayload;
import vip.bitcove.nexus.web.data.po.SignPO;
import vip.bitcove.nexus.web.data.po.openapi.GenerateKeyPo;
import vip.bitcove.nexus.web.data.vo.CurrencyVO;
import vip.bitcove.nexus.web.data.vo.SymbolVO;
import vip.bitcove.nexus.web.service.ExchangeService;

import javax.servlet.http.HttpServletRequest;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/v2")
@Slf4j
public class MetaV2Controller extends BaseController {

    @Autowired
    MetaWatchdog watchdog;

    @Value("${chain.ethereum-chainid}")
    int ethereumChainId;
    @Autowired
    Credentials credentials;

    @Autowired
    SysCurrentStateRepository sysCurrentStateRepository;

    @Autowired
    Markets markets;

    @Autowired
    InviterRepository inviterRepository;

    @Autowired
    OpenApiSecretRepository openApiSecretRepository;

    @Autowired
    ExchangeService exchangeService;

    @GetMapping("/ex_secret")
    public ResponsePayload<OpenApiSecret> getSecretKey() {
        var u = tryGetUser(true);
        var exc = openApiSecretRepository.findByAddress(u.getPubkey());
        if (exc != null) {
            String s = exc.getAppSecret();
            char first = s.charAt(0);
            char last = s.charAt(s.length() - 1);
            String xs = first + "**************" + last;
            exc.setAppSecret(xs);
        }
        return ResponsePayload.ok(exc);
    }

    @DeleteMapping("/ex_secret")
    public ResponsePayload<String> deleteSecretKey() {
        openApiSecretRepository.deleteByAddress(tryGetUser(true).getPubkey());
        return ResponsePayload.ok("ok");
    }

    @PostMapping("/ex_secret")
    public ResponsePayload<OpenApiSecret> generateSecretKey(@RequestBody GenerateKeyPo po) {
        String nonce = credentials.consume(po.getNonce())
                .orElseThrow(() -> new CodeFormattedException(ErrorMsg.SIGNATURE_CHECK_ERROR));
        String address = "";
        if ("substrate".equalsIgnoreCase(po.getWallet())) {
            nonce = String.format("<Bytes>%s</Bytes>", nonce);
            if (!Sr25519.verifyIdentity(po.getSignature(), po.getPubkey(), nonce)) {
                throw new CodeFormattedException(ErrorMsg.AUTH_FAILED);
            }
            address = po.getPubkey();
        } else if ("ethereum".equalsIgnoreCase(po.getWallet())) {
            if (!ECDSA.verify(po.getSignature(), po.getPubkey(), nonce)) {
                throw new CodeFormattedException(ErrorMsg.AUTH_FAILED);
            }
            address = AddressConvertor.convertEthAddressToSub(po.getPubkey(), ethereumChainId);
        }
        var exchaner = openApiSecretRepository.findByAddress(address);
        if (exchaner == null) {
            exchaner = new OpenApiSecret().setAddress(address);
        }
        exchaner.setAppSecret(RandomString.make(16));
        Calendar cld = Calendar.getInstance();
        cld.setTime(new Date());
        if (po.effectiveDays > 0) {
            cld.add(Calendar.DATE, po.effectiveDays);
            exchaner.setExpireAt(cld.getTime());
        } else if (po.effectiveDays == 0) {
            return ResponsePayload.fail("effective days can't be 0", 0);
        } else {
            exchaner.setExpireAt(null);
        }
        exchaner = openApiSecretRepository.save(exchaner);
        return ResponsePayload.ok(exchaner);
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

        ResponsePayload<String> payload = null;
        String invitee = "";
        if ("substrate".equals(po.getWallet())) {
            String nonce = credentials.consume(po.getNonce())
                    .orElseThrow(() -> new CodeFormattedException(ErrorMsg.SIGNATURE_CHECK_ERROR));
            nonce = String.format("<Bytes>%s</Bytes>", nonce);
            if (!Sr25519.verifyIdentity(po.getSignature(), po.getPubkey(), nonce)) {
                throw new CodeFormattedException(ErrorMsg.AUTH_FAILED);
            }
            payload = ResponsePayload.ok(credentials.initToken(po.getPubkey()));
            invitee = po.getPubkey();
        } else if ("ethereum".equals(po.getWallet())) {
            String nonce = credentials.consume(po.getNonce())
                    .orElseThrow(() -> new CodeFormattedException(ErrorMsg.SIGNATURE_CHECK_ERROR));
            if (!ECDSA.verify(po.getSignature(), po.getPubkey(), nonce)) {
                throw new CodeFormattedException(ErrorMsg.AUTH_FAILED);
            }
            invitee = AddressConvertor.convertEthAddressToSub(po.getPubkey(), ethereumChainId);
            payload = ResponsePayload.ok(credentials.initToken(invitee));
        } else {
            throw new CodeFormattedException(ErrorMsg.WALLET_ERROR);
        }

        if (!ObjectUtils.isEmpty(po.getInviter())) {
            inviterRepository.saveIfAbsent(po.getInviter().trim(), invitee);
        }
        return payload;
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
