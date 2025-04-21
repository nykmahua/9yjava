package com.vire.code.gateway.exception;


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
import org.springframework.web.server.ResponseStatusException;


// @Component
@RestControllerAdvice
public class GateWayExceptionHandlerAdvice {

    private final Logger LOG = LoggerFactory.getLogger(GateWayExceptionHandlerAdvice.class);

    @ExceptionHandler(value = {ResponseStatusException.class})
    public Result handle(ResponseStatusException ex) {
        LOG.error("response status exception, ", ex);
        return Result.fail(SystemErrorType.GATEWAY_ERROR);
    }

    @ExceptionHandler(value = {ConnectTimeoutException.class})
    public Result handle(ConnectTimeoutException ex) {
        LOG.error("connect timeout exception, ", ex);
        return Result.fail(SystemErrorType.GATEWAY_CONNECT_TIME_OUT);
    }

    @ExceptionHandler(value = {NotFoundException.class})
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Result handle(NotFoundException ex) {
        LOG.error("not found exception, ", ex);
        return Result.fail(SystemErrorType.GATEWAY_NOT_FOUND_SERVICE);
    }

    @ExceptionHandler(value = {RuntimeException.class})
    public Result handle(RuntimeException ex) {
        LOG.error("runtime exception, ", ex);
        return Result.fail(SystemErrorType.SYSTEM_ERROR);
    }

    @ExceptionHandler(value = {Exception.class})
    public Result handle(Exception ex) {
        LOG.error("exception:", ex);
        return Result.fail(SystemErrorType.SYSTEM_ERROR, ex.getMessage());
    }

    @ExceptionHandler(value = {Throwable.class})
    public Result handle(Throwable throwable) {
        Result result = Result.fail(SystemErrorType.SYSTEM_ERROR_CODE);
        if (throwable instanceof ResponseStatusException) {
            result = handle((ResponseStatusException) throwable);
        } else if (throwable instanceof ConnectTimeoutException) {
            result = handle((ConnectTimeoutException) throwable);
        } else if (throwable instanceof NotFoundException) {
            result = handle((NotFoundException) throwable);
        } else if (throwable instanceof RuntimeException) {
            result = handle((RuntimeException) throwable);
        } else if (throwable instanceof Exception) {
            result = handle((Exception) throwable);
        }
        return result;
    }
}
