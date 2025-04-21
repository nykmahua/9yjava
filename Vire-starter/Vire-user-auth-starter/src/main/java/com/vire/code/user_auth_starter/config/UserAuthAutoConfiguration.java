package com.vire.code.user_auth_starter.config;

import com.vire.code.user_auth_starter.constants.CommonConstants;
import com.vire.code.user_auth_starter.service.AuthService;
import org.checkerframework.checker.units.qual.A;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @author liaojc
 * @date 2024/8/22 18:09
 */
@Configuration
@ConditionalOnProperty(value = "user.auth.enable", havingValue = "true", matchIfMissing = true)
@AutoConfigureAfter(UserLoginAutoConfiguration.class)
@Import(value = {PermissionAspect.class, LicenseAutoConfiguration.class})
public class UserAuthAutoConfiguration {

    @Bean
    public AuthInterceptor authInterceptor(AuthService authService) {
        return new AuthInterceptor(authService);
    }

    @Bean
    public WebMvcConfigurer authWebMvcConfig(AuthInterceptor authInterceptor) {
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(InterceptorRegistry registry) {
                registry.addInterceptor(authInterceptor)
                        .addPathPatterns("/**")
                        .excludePathPatterns(CommonConstants.EXCLUDE_URL);
            }
        };
    }
}
