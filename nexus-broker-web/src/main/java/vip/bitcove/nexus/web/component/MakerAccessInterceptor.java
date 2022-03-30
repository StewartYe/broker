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

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

@Slf4j
public class MakerAccessInterceptor extends HandlerInterceptorAdapter {

    @Autowired
    private MakerRepository makerRepository;

    @Autowired
    private Credentials credentials;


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
        if( uri.contains("api")) {
            String token = request.getHeader(PredefineHeaders.Token.getHeader());
            var user = credentials.verify(token);
            user.ifPresent(pubkey -> ((UserContext) request.getAttribute(KeyFormatter.userContextKey())).auth(pubkey));
            return true;
        }

        RepeatableRequestWrapper wrapper = (RepeatableRequestWrapper) request;
        String address = request.getHeader(PredefineHeaders.Address.getHeader());
        Maker maker = makerRepository.findByAddress(address);
        if (maker == null) {
            throw new CodeFormattedException(ErrorMsg.AUTH_FAILED);
        }
        String timestamp = request.getHeader(PredefineHeaders.Timestamp.getHeader());
        String signature = request.getHeader(PredefineHeaders.Sha1Signature.getHeader());
        List<String> signElements = new ArrayList<>();
        signElements.add(maker.appSecret);
        signElements.add(timestamp);
        signElements.add(uri);
        String body = wrapper.getBody();
        if (!StringUtils.isEmpty(body)) {
            HashMap<String, Object> map = JSONObject.parseObject(body, HashMap.class);
            List<String> keys = new ArrayList<>(map.keySet());
            Collections.sort(keys);
            keys.forEach(k -> {
                String value = map.getOrDefault(k, "").toString();
                signElements.add(value);
            });
        }
        String plainText = String.join(",", signElements);
        String sign = HMAC.hmacSha1Encrypt(plainText, maker.appSecret);
        if (sign.equalsIgnoreCase(signature)) {
            ((UserContext) request.getAttribute(KeyFormatter.userContextKey())).auth(address);
            return true;
        } else {
            throw new CodeFormattedException(ErrorMsg.AUTH_FAILED);
        }
    }


    public String[] includePaths() {
        return new String[]{"/api/**","/maker/**"};
    }
}
