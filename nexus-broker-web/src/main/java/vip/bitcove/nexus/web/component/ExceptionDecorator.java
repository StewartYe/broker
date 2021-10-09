package vip.bitcove.nexus.web.component;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.converter.HttpMessageConversionException;
import org.springframework.web.HttpMediaTypeException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import vip.bitcove.nexus.core.exception.CodeFormattedException;
import vip.bitcove.nexus.core.exception.ErrorMsg;
import vip.bitcove.nexus.web.data.ResponsePayload;

import java.util.Locale;

@ControllerAdvice
@Slf4j
public class ExceptionDecorator {

    @Autowired
    private MessageSource i18n;

    @ResponseBody
    @ExceptionHandler({HttpRequestMethodNotSupportedException.class, HttpMediaTypeException.class, HttpMessageConversionException.class})
    ResponsePayload<Void> handleHttpException(Exception ignore) {
        return ResponsePayload.fail(i18n.getMessage(ErrorMsg.HTTP_METHOD_ERROR.name(), null, Locale.ENGLISH),
                ErrorMsg.HTTP_METHOD_ERROR.getCode());
    }

    @ResponseBody
    @ExceptionHandler(CodeFormattedException.class)
    ResponsePayload<Void> handleKnownException(CodeFormattedException e) {
        return ResponsePayload.fail(i18n.getMessage(e.getErrorMsg().name(), null, getLocale()),
                e.getErrorMsg().getCode());
    }

    @ResponseBody
    @ExceptionHandler(Exception.class)
    ResponsePayload<Void> handleException(Exception e) {
        log.error("Uncaught exception: ", e);
        return ResponsePayload.fail(i18n.getMessage(ErrorMsg.SYSTEM_ERROR.name(), null, getLocale()),
                ErrorMsg.SYSTEM_ERROR.getCode());
    }

    private Locale getLocale() {
        return Locale.ENGLISH;
    }
}
