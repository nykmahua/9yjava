package com.vire.code.user_auth_starter.config;

import com.vire.code.base.constants.AuthErrorType;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.exception.ServiceException;
import com.vire.code.user_auth_starter.annotation.HasPermission;
import com.vire.code.user_auth_starter.service.AuthService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/31 18:30
 */
@Aspect
@Slf4j
public class PermissionAspect {

    @Autowired
    private AuthService authService;

    @Pointcut("@annotation(com.vire.code.user_auth_starter.annotation.HasPermission) || @annotation(com.vire.code.user_auth_starter.annotation.HasPermission.HasPermissions)")
    public void pointcut() {
    }

    /**
     * 在真正方法执行前执行
     *
     * @param joinPoint
     */
    @Before(value = "pointcut()")
    public void before(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        Object target = joinPoint.getThis();
        Class<?> targetClass = target.getClass();
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Class[] parameterTypes = signature.getParameterTypes();

        HasPermission[] annotation = signature.getMethod().getAnnotationsByType(HasPermission.class);
        List<HasPermission> annotations = Arrays.stream(annotation).filter(a -> !Objects.equals(a.method(), "")).collect(Collectors.toList());

        List<String> permissionCodeList = new ArrayList<>();
        for (HasPermission hasPermission : annotations) {
            String permission = hasPermission.permission();
            String method = hasPermission.method();
            if (StringUtils.isEmpty(method)) {
                permissionCodeList.add(permission);
                continue;
            }
            try {
                Method method1 = targetClass.getMethod(method, parameterTypes);
                Object invoke = method1.invoke(target, args);
                if ((Boolean) invoke) {
                    permissionCodeList.add(permission);
                }
            } catch (ServiceException se) {
                throw se;
            } catch (Exception e) {
                log.error("方法" + method + "调用异常", e);
                throw new ServiceException("方法" + method + "调用异常");
            }
        }

        // 超级管理员放行
        if (LoginUtil.isAdmin()) {
            return;
        }

        boolean contain = authService.existPermissions(LoginUtil.currentUserId(), permissionCodeList);
        if (!contain) {
            log.error("目标方法:{}, 所需权限:{}, 无访问权限", joinPoint.getSignature().getName(), String.join(",", permissionCodeList));
            throw new ServiceException(AuthErrorType.PERMISSION_DENIED, "无对应访问权限");
        }
    }
}
