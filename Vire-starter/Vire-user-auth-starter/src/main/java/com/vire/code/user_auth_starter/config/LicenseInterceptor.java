package com.vire.code.user_auth_starter.config;

import cn.hutool.core.collection.CollectionUtil;
import com.vire.code.base.constants.AuthConstants;
import com.vire.code.base.constants.LicenseErrorType;
import com.vire.code.base.enums.ProductLimitEnum;
import com.vire.code.constants.SystemConstant;
import com.vire.code.entity.vo.Result;
import com.vire.code.exception.ErrorType;
import com.vire.code.user_auth_starter.annotation.HasLicense;
import com.vire.code.user_auth_starter.annotation.HasPermission;
import com.vire.code.user_auth_starter.service.AuthService;
import com.vire.code.utils.JsonUtils;
import com.vire.code.utils.StringUtils;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.http.HttpStatus;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * @author liaojc
 * @date 2024/8/22 17:09
 */
public class LicenseInterceptor implements HandlerInterceptor {

    private AuthService authService;

    public LicenseInterceptor(AuthService authService) {
        this.authService = authService;
    }


    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        if (handler instanceof HandlerMethod) {
            HandlerMethod method = (HandlerMethod) handler;
            Set<HasLicense> allMergedAnnotations = AnnotatedElementUtils.findMergedRepeatableAnnotations(method.getMethod(), HasLicense.class);
            if (CollectionUtil.isEmpty(allMergedAnnotations)) {
                return true;
            }
            for (HasLicense licenseAnnotation: allMergedAnnotations) {
                ProductLimitEnum type = licenseAnnotation.type();
                int[] permissive = licenseAnnotation.permissive();
                int[] prohibition = licenseAnnotation.prohibition();

                boolean contain = authService.containLicense(type,
                        IntStream.of(permissive).boxed().collect(Collectors.toList()),
                        IntStream.of(prohibition).boxed().collect(Collectors.toList()));
                if (!contain) {
                    unauthorized(response, LicenseErrorType.LICENSE_LIMIT, "无对应访问权限");
                    return false;
                }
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
