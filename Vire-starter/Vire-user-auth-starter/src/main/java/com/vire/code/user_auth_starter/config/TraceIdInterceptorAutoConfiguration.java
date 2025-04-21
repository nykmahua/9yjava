package com.vire.code.user_auth_starter.config;

import cn.hutool.core.lang.UUID;
import com.vire.code.base.constants.AuthConstants;
import com.vire.code.user_auth_starter.constants.CommonConstants;
import com.vire.code.user_auth_starter.service.AuthService;
import com.vire.code.utils.StringUtils;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/12 17:05
 */
@Configuration
public class TraceIdInterceptorAutoConfiguration {

    @Bean
    public TraceIdInterceptor traceIdInterceptor() {
        return new TraceIdInterceptor();
    }

    @Bean
    public WebMvcConfigurer traceWebMvcConfig(TraceIdInterceptor traceIdInterceptor) {
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(InterceptorRegistry registry) {
                registry.addInterceptor(traceIdInterceptor)
                        .addPathPatterns("/**")
                        .excludePathPatterns(CommonConstants.EXCLUDE_URL);
            }
        };
    }

    private static class TraceIdInterceptor implements HandlerInterceptor {
        @Override
        public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
            String traceId = request.getHeader(com.vire.code.base.constants.CommonConstants.TRACE_ID_KEY);
            String targetTraceId;
            if (StringUtils.isNotBlank(traceId)) {
                targetTraceId = traceId;
            } else {
                targetTraceId = UUID.fastUUID().toString(true);
            }
            MDC.put(com.vire.code.base.constants.CommonConstants.TRACE_ID_KEY, targetTraceId);
            return true;
        }
    }
}
