package com.vire.code.evaluate.exceptionhandler;

import com.vire.code.entity.vo.Result;
import com.vire.code.exception.DefaultGlobalExceptionHandlerAdvice;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;

@ControllerAdvice
@RestController
public class EeExceptionHandler extends DefaultGlobalExceptionHandlerAdvice {
    /**
     * 业务流程执行异常
     */
    public static final int ERROR_CODE = 30007;

    @ExceptionHandler(EeServiceException.class)
    public Result<?> serviceException(EeServiceException e) {
        return Result.fail(ERROR_CODE, e.getMessage());
    }

}
