package vip.bitcove.nexus.web.component;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ObjectUtils;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;
import vip.bitcove.nexus.dao.repository.ExchangerRepository;
import vip.bitcove.nexus.web.data.PredefineHeaders;
import vip.bitcove.nexus.web.data.UserContext;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Date;

@Slf4j
public class PrivateAccessInterceptor extends HandlerInterceptorAdapter {

    private final Credentials credentials;

    @Autowired
    private ExchangerRepository exchangerRepository;

    public PrivateAccessInterceptor(Credentials credentials) {
        this.credentials = credentials;
    }

    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String token = request.getHeader(PredefineHeaders.Token.getHeader());
        var user = credentials.verify(token);
        if( user.isPresent()) {
            ((UserContext) request.getAttribute(KeyFormatter.userContextKey())).auth(user.get());
        }else  {
            if(!ObjectUtils.isEmpty(token)) {
                var exchanger = exchangerRepository.findBySecretKey(token);
                if(exchanger != null && exchanger.expireAt.after(new Date())) {
                    ((UserContext) request.getAttribute(KeyFormatter.userContextKey())).auth(exchanger.address);
                }
            }
        }
        return true;
    }

    public String[] includePaths() {
        return new String[]{"/v2/balances", "/v2/order/**", "/v2/orders/**", "/v2/ex_secret"};
    }
}
