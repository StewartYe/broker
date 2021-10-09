package vip.bitcove.nexus.web.component;

import lombok.extern.slf4j.Slf4j;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import vip.bitcove.nexus.web.data.PredefineHeaders;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Slf4j
public class PrivateAccessInterceptor extends BaseInterceptor {

    private final Credentials credentials;

    public PrivateAccessInterceptor(Credentials credentials) {
        this.credentials = credentials;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (super.preHandle(request, response, handler)) {
            return true;
        }
        String token = request.getHeader(PredefineHeaders.Token.getHeader());
        var user = credentials.verify(token);
        user.ifPresent(up -> RequestContextHolder.getRequestAttributes().setAttribute(KeyFormatter.userCredential(), up, RequestAttributes.SCOPE_REQUEST));
        return user.isPresent();
    }

    @Override
    public String[] includePaths() {
        return new String[]{"/v2/balances", "/v2/order/*", "/v2/orders/*"};
    }
}
