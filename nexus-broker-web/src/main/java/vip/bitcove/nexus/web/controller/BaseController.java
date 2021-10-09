package vip.bitcove.nexus.web.controller;

import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import vip.bitcove.nexus.core.exception.CodeFormattedException;
import vip.bitcove.nexus.core.exception.ErrorMsg;
import vip.bitcove.nexus.web.component.KeyFormatter;
import vip.bitcove.nexus.web.data.UserContext;

public class BaseController {

    public UserContext tryGetUser() {
        UserContext user = (UserContext) RequestContextHolder.getRequestAttributes().getAttribute(KeyFormatter.userCredential(), RequestAttributes.SCOPE_REQUEST);
        if (user == null) {
            throw new CodeFormattedException(ErrorMsg.AUTH_FAILED);
        }
        return user;
    }
}
