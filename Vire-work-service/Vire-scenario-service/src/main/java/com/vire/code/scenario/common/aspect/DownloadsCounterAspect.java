package com.vire.code.scenario.common.aspect;

import com.vire.code.scenario.common.service.IDownloadsCounterService;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
public class DownloadsCounterAspect {

    @Autowired
    private IDownloadsCounterService downloadsCounterService;

    @Pointcut("@annotation(com.vire.code.scenario.common.aspect.DownloadsCounter)")
    public void pointcut() {
    }

    @After(value = "pointcut()")
    public void after(JoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        DownloadsCounter counterAnno = signature.getMethod().getAnnotation(DownloadsCounter.class);
        if (counterAnno == null) {
            return;
        }

        String fieldName = counterAnno.bisFieldName();
        int counterType = counterAnno.type();

        Object[] args = joinPoint.getArgs();
        String[] parameterNames = signature.getParameterNames();

        Object fieldValue = null;
        for (int i = 0; i < parameterNames.length; i++) {
            if (parameterNames[i].equals(fieldName)) {
                fieldValue = args[i];
            }
        }

        Long businessId = fieldValue instanceof Long ? (Long) fieldValue : null;
        if (businessId != null) {
            downloadsCounterService.increase(counterType, businessId);
        }
    }

}
