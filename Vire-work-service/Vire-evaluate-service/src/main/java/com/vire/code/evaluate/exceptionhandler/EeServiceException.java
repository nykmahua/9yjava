package com.vire.code.evaluate.exceptionhandler;

/**
 * 效能评估 业务流程异常，用于中断业务流程，返回错误信息
 */
public class EeServiceException extends RuntimeException{

    public EeServiceException(String message) {
        super(message);
    }

    @Override
    public synchronized Throwable fillInStackTrace() {
        //不需要堆栈信息
        return this;
    }
}
