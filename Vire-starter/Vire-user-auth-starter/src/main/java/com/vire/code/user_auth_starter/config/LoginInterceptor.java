package com.vire.code.user_auth_starter.config;

import com.vire.code.base.constants.AuthConstants;
import com.vire.code.base.constants.AuthErrorType;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.entity.vo.Result;
import com.vire.code.interceptor.UserInterceptor;
import com.vire.code.user_auth_starter.annotation.NoLogin;
import com.vire.code.user_auth_starter.service.AuthService;
import com.vire.code.user_auth_starter.utils.PwdUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Objects;

import static com.vire.code.user_auth_starter.config.AuthInterceptor.unauthorized;

/**
 * @author liaojc
 * @date 2024/8/22 17:09
 */
@Slf4j
public class LoginInterceptor implements HandlerInterceptor {

    private AuthService authService;

    public LoginInterceptor(AuthService authService) {
        this.authService = authService;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 重置状态
        LoginUtil.remove();

        // header:x-user-id
        if (handler instanceof HandlerMethod) {
            HandlerMethod method = (HandlerMethod) handler;
            NoLogin noLoginAnnotation = method.getMethodAnnotation(NoLogin.class);
            if (Objects.nonNull(noLoginAnnotation)) {
                return true;
            }

            NoLogin annotation = method.getBean().getClass().getAnnotation(NoLogin.class);
            if (Objects.nonNull(annotation)) {
                return true;
            }
            Long userId = null;
            String userIdStr = request.getHeader(AuthConstants.X_CLIENT_TOKEN_USER);
            if (Objects.nonNull(userIdStr)) {
                try {
                    userId = Long.parseLong(userIdStr);
                } catch (Exception e) {
                    unauthorized(response, AuthErrorType.USER_INVALID, "从header中用户ID解析失败");
                    return false;
                }
            }

            // 网关进入的请求, 正常逻辑不会走到这里来
            if (Objects.isNull(userId)) {
                userId = extractUserIdFromToken(request, response);
                // 最后仍然获取不到userId, 直接失败
                if (Objects.isNull(userId)) {
                    return false;
                }
            }

            if (userId == 0) {
                log.info("用户未登录，拦截请求：{}", method.getMethod().getName());
                unauthorized(response, AuthErrorType.USER_INVALID, "用户未登录");
                return false;
            }

            // 用户有效, 存在
            LoginUtil.cacheUser(userId);
            try {
                LoginUtil.cacheUserInfo(authService.userInfo(userId));
            } catch (Exception e) {
                log.error("获取用户信息失败, {}", e.getMessage());
                unauthorized(response, AuthErrorType.USER_INVALID, "获取用户信息失败");
                return false;
            }

            return true;
        }
        return true;
    }


    /**
     * 获取不到userId, 直接写返回流
     *
     * @param request
     * @param response
     * @return
     * @throws IOException
     */
    private Long extractUserIdFromToken(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // 检查请求头中是否存在x-client-token, 存在则解析获取到UserId, 不存在返回未登录
        try {
            String token = request.getHeader(UserInterceptor.X_CLIENT_TOKEN);
            if (StringUtils.isBlank(token)) {
                token = request.getParameter(UserInterceptor.X_CLIENT_TOKEN);
            }

            if (!PwdUtil.verityToken(token)) {
                // token验证失败
                unauthorized(response, AuthErrorType.INVALID_TOKEN, "token验证失败");
                return null;
            }

            Long userId = PwdUtil.getUserId(token);
            if (Objects.isNull(userId)) {
                unauthorized(response, AuthErrorType.INVALID_TOKEN, "用户ID获取失败");
                return null;
            }

            // 校验用户是否存在
            Result<Boolean> validUser = authService.isValidUser(userId);
            if (validUser.isFail() || !validUser.getData()) {
                unauthorized(response, validUser.getCode(), validUser.getMsg());
                return null;
            }
            return userId;
        } catch (Exception e) {
            unauthorized(response, AuthErrorType.USER_INVALID, "解析用户异常");
            return null;
        }
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
        HandlerInterceptor.super.postHandle(request, response, handler, modelAndView);
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 如果用户缓存, 请求用户缓存
        if (Objects.nonNull(LoginUtil.currentUserId())) {
            LoginUtil.remove();
        }
    }
}
