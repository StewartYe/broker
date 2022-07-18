package vip.bitcove.nexus.web.component;

import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;
import vip.bitcove.nexus.core.dto.OpenApiSecret;
import vip.bitcove.nexus.core.exception.CodeFormattedException;
import vip.bitcove.nexus.core.exception.ErrorMsg;
import vip.bitcove.nexus.dao.repository.OpenApiSecretRepository;
import vip.bitcove.nexus.web.data.PredefineHeaders;
import vip.bitcove.nexus.web.data.UserContext;
import vip.bitcove.nexus.web.data.po.maker.MakerSubmitOrderPO;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.*;

@Slf4j
public class OpenApiAccessInterceptor extends HandlerInterceptorAdapter {

    @Autowired
    private OpenApiSecretRepository openApiSecretRepository;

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
        String token = null;
        RepeatableRequestWrapper wrapper = (RepeatableRequestWrapper) request;
        String address = request.getHeader(PredefineHeaders.Address.getHeader());

        var t = credentials.verify(address);
        if (t.isPresent()) {
            token = t.get();
        }else {
            OpenApiSecret openApiSecret = openApiSecretRepository.findByAddress(address);
            if (openApiSecret == null) {
                throw new CodeFormattedException(ErrorMsg.AUTH_FAILED);
            }
            token = openApiSecret.appSecret;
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
        return new String[]{"/v3/**", "/api/**"};
    }
}