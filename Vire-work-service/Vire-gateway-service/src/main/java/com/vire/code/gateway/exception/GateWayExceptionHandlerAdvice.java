package com.vire.code.gateway.exception;


import com.vire.code.base.i18n.I18nMessageService;
import com.vire.code.entity.vo.Result;
import com.vire.code.enums.SystemErrorType;
import io.netty.channel.ConnectTimeoutException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.support.NotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.ResponseStatusException;


// @Component
@RestControllerAdvice
public class GateWayExceptionHandlerAdvice {

    private final Logger LOG = LoggerFactory.getLogger(GateWayExceptionHandlerAdvice.class);
    private final I18nMessageService i18nMessageService;

    public GateWayExceptionHandlerAdvice(I18nMessageService i18nMessageService) {
        this.i18nMessageService = i18nMessageService;
    }

    @ExceptionHandler(value = {ResponseStatusException.class})
    public Result handle(ResponseStatusException ex, ServerWebExchange exchange) {
        LOG.error("response status exception, ", ex);
        return translate(Result.fail(SystemErrorType.GATEWAY_ERROR), exchange);
    }

    @ExceptionHandler(value = {ConnectTimeoutException.class})
    public Result handle(ConnectTimeoutException ex, ServerWebExchange exchange) {
        LOG.error("connect timeout exception, ", ex);
        return translate(Result.fail(SystemErrorType.GATEWAY_CONNECT_TIME_OUT), exchange);
    }

    @ExceptionHandler(value = {NotFoundException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Result handle(NotFoundException ex, ServerWebExchange exchange) {
        LOG.error("not found exception, ", ex);
        return translate(Result.fail(SystemErrorType.GATEWAY_NOT_FOUND_SERVICE), exchange);
    }

    @ExceptionHandler(value = {RuntimeException.class})
    public Result handle(RuntimeException ex, ServerWebExchange exchange) {
        LOG.error("runtime exception, ", ex);
        return translate(Result.fail(SystemErrorType.SYSTEM_ERROR), exchange);
    }

    @ExceptionHandler(value = {Exception.class})
    public Result handle(Exception ex, ServerWebExchange exchange) {
        LOG.error("exception:", ex);
        return translate(Result.fail(SystemErrorType.SYSTEM_ERROR, ex.getMessage()), exchange);
    }

    @ExceptionHandler(value = {Throwable.class})
    public Result handle(Throwable throwable, ServerWebExchange exchange) {
        Result result = Result.fail(SystemErrorType.SYSTEM_ERROR_CODE);
        if (throwable instanceof ResponseStatusException) {
            result = handle((ResponseStatusException) throwable, exchange);
        } else if (throwable instanceof ConnectTimeoutException) {
            result = handle((ConnectTimeoutException) throwable, exchange);
        } else if (throwable instanceof NotFoundException) {
            result = handle((NotFoundException) throwable, exchange);
        } else if (throwable instanceof RuntimeException) {
            result = handle((RuntimeException) throwable, exchange);
        } else if (throwable instanceof Exception) {
            result = handle((Exception) throwable, exchange);
        }
        return translate(result, exchange);
    }

    private Result translate(Result result, ServerWebExchange exchange) {
        i18nMessageService.translateResult(result, exchange.getLocaleContext().getLocale());
        return result;
    }
}
