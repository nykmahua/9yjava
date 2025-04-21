package com.vire.code.scenario.module.config;

import com.vire.code.scenario.module.utils.ModelJniInvokeManager;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/**
 * 在方法执行后，将ThreadLocal清除，避免线程池复用等问题。
 *
 * @author luohuanran@vire.cn
 * @date 2025/3/6 10:46
 */
@Aspect
@Slf4j
@Component
public class LibraryAspect {

    @Pointcut("execution(* com.vire.code.scenario.module.controller.*.*(..))")
    public void pointcut() {
    }

    /**
     * @param joinPoint
     */
    @Around(value = "pointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        try {
            return joinPoint.proceed();
        } finally {
            ModelJniInvokeManager.clearCurrentUsedModelLibraryId();
            ModelJniInvokeManager.clearCurrentNeedLoadPlugin();
        }
    }

}
