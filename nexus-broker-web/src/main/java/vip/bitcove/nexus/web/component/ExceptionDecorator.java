package vip.bitcove.nexus.web.component;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.converter.HttpMessageConversionException;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.HttpMediaTypeException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import vip.bitcove.nexus.core.exception.CodeFormattedException;
import vip.bitcove.nexus.core.exception.ErrorMsg;
import vip.bitcove.nexus.web.data.ResponsePayload;
import vip.bitcove.nexus.web.data.UserContext;

import java.util.Locale;

@ControllerAdvice
@Slf4j
public class ExceptionDecorator {

    @Autowired
    private MessageSource i18n;

    @ResponseBody
    @ExceptionHandler({HttpRequestMethodNotSupportedException.class, HttpMediaTypeException.class, HttpMessageConversionException.class})
    ResponsePayload<Void> handleHttpException(Exception ignore) {
        return ResponsePayload.fail(tryGetError(ErrorMsg.HTTP_METHOD_ERROR), ErrorMsg.HTTP_METHOD_ERROR.getCode());
    }

    @ResponseBody
    @ExceptionHandler(CodeFormattedException.class)
    ResponsePayload<Void> handleWellKnownException(CodeFormattedException e) {
        String message = tryGetError(e.getErrorMsg());
        if(!ObjectUtils.isEmpty(e.getParams())) {
            message = String.format(message, e.getParams().toArray());
        }
        return ResponsePayload.fail(tryGetError(e.getErrorMsg()), e.getErrorMsg().getCode());
    }

    @ResponseBody
    @ExceptionHandler(Exception.class)
    ResponsePayload<Void> handleException(Exception e) {
        log.error("Uncaught exception: ", e);
        return ResponsePayload.fail(tryGetError(ErrorMsg.SYSTEM_ERROR), ErrorMsg.SYSTEM_ERROR.getCode());
    }

    private String tryGetError(ErrorMsg msg) {
        try {
            return i18n.getMessage(msg.name(), null, tryGetUserLocale());
        } catch (Exception e) {
            return msg.getEnUS();
        }
    }

    public Locale tryGetUserLocale() {
        RequestAttributes attr = RequestContextHolder.getRequestAttributes();
        if (attr == null) {
            return Locale.ENGLISH;
        }
        var user = (UserContext) ((ServletRequestAttributes) attr).getRequest().getAttribute(KeyFormatter.userContextKey());
        if (user == null) {
            return Locale.ENGLISH;
        }
        return user.getLocale();
    }
}
