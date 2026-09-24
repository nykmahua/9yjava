package com.vire.code.task.exception;

import com.vire.code.exception.ServiceException;
import org.junit.jupiter.api.Test;
import org.springframework.web.method.annotation.ExceptionHandlerMethodResolver;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TaskGlobalExceptionHandlerTest {

    @Test
    void shouldResolveEachExceptionToOneHandler() {
        ExceptionHandlerMethodResolver resolver = new ExceptionHandlerMethodResolver(TaskGlobalExceptionHandler.class);

        Method serviceExceptionHandler = resolver.resolveMethodByThrowable(new ServiceException("业务异常"));
        Method runtimeExceptionHandler = resolver.resolveMethodByThrowable(new RuntimeException("运行异常"));
        Method checkedExceptionHandler = resolver.resolveMethodByThrowable(new Exception("普通异常"));

        assertNotNull(serviceExceptionHandler);
        assertNotNull(runtimeExceptionHandler);
        assertNotNull(checkedExceptionHandler);
        assertEquals("baseException", serviceExceptionHandler.getName());
        assertEquals("runtimeException", runtimeExceptionHandler.getName());
        assertEquals("exception", checkedExceptionHandler.getName());
    }
}
