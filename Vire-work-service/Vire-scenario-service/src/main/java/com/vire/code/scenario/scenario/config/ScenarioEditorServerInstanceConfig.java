package com.vire.code.scenario.scenario.config;

import com.vire.code.scenario.scenario.consts.Constants;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import com.vire.code.scenario.scenario.utils.ServerInstanceUtil;
import com.vire.code.user_auth_starter.constants.CommonConstants;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * @author limeijin@vire.cn
 * @since 2025/2/17 15:10
 */
@Configuration
public class ScenarioEditorServerInstanceConfig {

    @Bean
    public WebMvcConfigurer scenarioEditorInterceptor() {
        ScenarioEditorInterceptor interceptor = new ScenarioEditorInterceptor();
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(InterceptorRegistry registry) {
                registry.addInterceptor(interceptor)
                        .addPathPatterns("/**")
                        .excludePathPatterns(CommonConstants.EXCLUDE_URL);
            }
        };
    }

    static public class ScenarioEditorInterceptor implements HandlerInterceptor {
        @Override
        public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
            String scenarioEditId = request.getParameter(Constants.SCENARIO_EDIT_ID);
            if (StringUtils.isNoneEmpty(scenarioEditId)) {
                String instanceId = ScenarioNativeUtil.getEditorIdWithInstanceId(scenarioEditId);
                ServerInstanceUtil.setServerInstanceId(instanceId);
            }

            return HandlerInterceptor.super.preHandle(request, response, handler);
        }

        @Override
        public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception {
            ServerInstanceUtil.remove();
            HandlerInterceptor.super.postHandle(request, response, handler, modelAndView);
        }
    }

}
