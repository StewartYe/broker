package vip.bitcove.nexus.web.component;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;
import vip.bitcove.nexus.core.dto.Maker;
import vip.bitcove.nexus.core.exception.CodeFormattedException;
import vip.bitcove.nexus.core.exception.ErrorMsg;
import vip.bitcove.nexus.dao.repository.MakerRepository;
import vip.bitcove.nexus.web.data.PredefineHeaders;
import vip.bitcove.nexus.web.data.UserContext;
import vip.bitcove.nexus.web.data.po.maker.MakerSubmitOrderPO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.*;

@Slf4j
public class MakerAccessInterceptor extends HandlerInterceptorAdapter {

    @Autowired
    private MakerRepository makerRepository;

    @Autowired
    private Credentials credentials;


    public static void main(String[] args) throws Exception {
        String s = "ORxupw6tmP9Nnmtl,1655199124,/v3/orders/wETHUSDT?page=1&size=10&pending=true";
        String s1 = HMAC.hmacSha256Encrypt(s, "ORxupw6tmP9Nnmtl");
        System.out.println(s1);
    }
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        String uri = request.getRequestURI();
        if(uri.contains("kline")
                || uri.contains("symbols")
                || uri.contains("depth")
                || uri.contains("nonce")
                || uri.contains("token")) {
            return true;
        }
        String token = null;
        RepeatableRequestWrapper wrapper = (RepeatableRequestWrapper) request;
        String address = request.getHeader(PredefineHeaders.Address.getHeader());
        if( uri.contains("api")|| uri.contains("v3")) {
            var t = credentials.verify(address);
            if (t.isEmpty()) {
                throw new CodeFormattedException(ErrorMsg.AUTH_FAILED);
            }
            token = t.get();
        }else {
            Maker maker = makerRepository.findByAddress(address);
            if (maker == null) {
                throw new CodeFormattedException(ErrorMsg.AUTH_FAILED);
            }
            token = maker.appSecret;
        }
        String timestamp = request.getHeader(PredefineHeaders.Timestamp.getHeader());
        String signature = request.getHeader(PredefineHeaders.Sha1Signature.getHeader());
        List<String> signElements = new ArrayList<>();
        signElements.add(token);
        signElements.add(timestamp);
        signElements.add(uri);
        String body = wrapper.getBody();
        if (!StringUtils.isEmpty(body)) {
            if(body.startsWith("[") && body.endsWith("]")){
                List<MakerSubmitOrderPO> pos = JSONObject.parseArray(body, MakerSubmitOrderPO.class);
                pos.forEach(p-> signElements.add(p.toString()));
            }else {
                System.out.println(body);
                HashMap<String, Object> map = JSONObject.parseObject(body, HashMap.class);
                List<String> keys = new ArrayList<>(map.keySet());
                Collections.sort(keys);
                keys.forEach(k -> {
                    var v = map.get(k);
                    if (v != null) {
                        signElements.add(v.toString());
                    }
                });
            }
        }
        String plainText = String.join(",", signElements);
        String sign = HMAC.hmacSha256Encrypt(plainText, token);
        if (sign.equalsIgnoreCase(signature)) {
            ((UserContext) request.getAttribute(KeyFormatter.userContextKey())).auth(address);
            return true;
        } else {
            throw new CodeFormattedException(ErrorMsg.AUTH_FAILED);
        }
    }

    public String[] includePaths() {
        return new String[]{"/v3/**", "/api/**","/maker/**"};
    }
}