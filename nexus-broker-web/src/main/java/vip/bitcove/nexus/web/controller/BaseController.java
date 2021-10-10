package vip.bitcove.nexus.web.controller;

import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import vip.bitcove.nexus.core.exception.CodeFormattedException;
import vip.bitcove.nexus.core.exception.ErrorMsg;
import vip.bitcove.nexus.web.component.KeyFormatter;
import vip.bitcove.nexus.web.data.UserContext;

public class BaseController {

    public UserContext tryGetUser(boolean auth) {
        RequestAttributes attr = RequestContextHolder.getRequestAttributes();
        if (attr == null) {
            throw new CodeFormattedException(ErrorMsg.AUTH_FAILED);
        }
        var user = (UserContext) ((ServletRequestAttributes) attr).getRequest().getAttribute(KeyFormatter.userContextKey());
        if (user == null) {
            throw new CodeFormattedException(ErrorMsg.AUTH_FAILED);
        }
        if (auth && !user.isAuthenticated()) {
            throw new CodeFormattedException(ErrorMsg.AUTH_FAILED);
        }
        return user;
    }
}
