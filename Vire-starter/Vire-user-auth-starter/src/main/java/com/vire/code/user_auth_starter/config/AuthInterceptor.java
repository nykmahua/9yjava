package com.vire.code.user_auth_starter.config;

import cn.hutool.core.collection.CollectionUtil;
import com.vire.code.base.constants.AuthConstants;
import com.vire.code.base.constants.AuthErrorType;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.constants.SystemConstant;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ErrorType;
import com.vire.code.user_auth_starter.annotation.HasPermission;
import com.vire.code.user_auth_starter.service.AuthService;
import com.vire.code.utils.JsonUtils;
import com.vire.code.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.http.HttpStatus;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * @author liaojc
 * @date 2024/8/22 17:09
 */
@Slf4j
public class AuthInterceptor implements HandlerInterceptor {

    private AuthService authService;

    public AuthInterceptor(AuthService authService) {
        this.authService = authService;
    }


    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (handler instanceof HandlerMethod) {
            HandlerMethod method = (HandlerMethod) handler;
            Set<HasPermission> allMergedAnnotations = AnnotatedElementUtils.findMergedRepeatableAnnotations(method.getMethod(), HasPermission.class);
            if (CollectionUtil.isEmpty(allMergedAnnotations)) {
                return true;
            }

            List<String> permissionCodeList = new ArrayList<>();
            for (HasPermission hasPermission : allMergedAnnotations) {
                if (Objects.equals(hasPermission.method(), "")) {
                    permissionCodeList.add(hasPermission.permission());
                }
            }

            // 超级管理员放行
            if (LoginUtil.isAdmin()) {
                return true;
            }

            boolean contain = authService.existPermissions(LoginUtil.currentUserId(), permissionCodeList);
            if (!contain) {
                log.error("目标接口:{}, 所需权限:{}, 无访问权限", request.getRequestURI(), String.join(",", permissionCodeList));
                unauthorized(response, AuthErrorType.PERMISSION_DENIED, "无对应访问权限");
                return false;
            }
        }

        return true;
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        HandlerInterceptor.super.postHandle(request, response, handler, modelAndView);
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        HandlerInterceptor.super.afterCompletion(request, response, handler, ex);
    }

    public static void unauthorized(HttpServletResponse response, ErrorType errorType, String message) throws IOException {
        response.addHeader("content-type", SystemConstant.CONTENT_TYPE);
        String messageT;
        if (StringUtils.isNotBlank(message)) {
            messageT = message;
        } else {
            messageT = errorType.getMsg();
        }
        Integer code = errorType.getCode();
        unauthorized(response, code, messageT);
    }

    public static void unauthorized(HttpServletResponse response, Integer code, String message) throws IOException {
        response.addHeader("content-type", SystemConstant.CONTENT_TYPE);
        Result<?> result = Result.fail(code, message);
        if (AuthConstants.needChangeStatusCodeToUnAuthorized(code)) {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
        }
        response.getWriter().write(JsonUtils.toJson(result));
    }
}
