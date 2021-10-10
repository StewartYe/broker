package vip.bitcove.nexus.web.component;

import com.google.common.base.Strings;
import org.springframework.web.servlet.handler.HandlerInterceptorAdapter;
import vip.bitcove.nexus.web.data.PredefineHeaders;
import vip.bitcove.nexus.web.data.UserContext;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Locale;


public class BaseInterceptor extends HandlerInterceptorAdapter {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String locale = request.getHeader(PredefineHeaders.Locale.getHeader());
        request.setAttribute(KeyFormatter.userContextKey(), UserContext.of(parseLocale(locale)));
        return true;
    }

    public String[] includePaths() {
        return new String[]{"/**"};
    }

    private static Locale parseLocale(String locale) {
        if (Strings.isNullOrEmpty(locale)) {
            return Locale.ENGLISH;
        }
        try {
            String[] s = locale.split("_", 2);
            return new Locale(s[0], s[1]);
        } catch (Exception e) {
            return Locale.ENGLISH;
        }
    }
}
