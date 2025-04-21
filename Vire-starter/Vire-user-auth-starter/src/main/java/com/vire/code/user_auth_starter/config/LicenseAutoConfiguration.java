package com.vire.code.user_auth_starter.config;

import com.vire.code.user_auth_starter.constants.CommonConstants;
import com.vire.code.user_auth_starter.service.AuthService;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * @author liaojc
 * @date 2024/8/22 18:09
 */
@Configuration
@AutoConfigureAfter(UserLoginAutoConfiguration.class)
public class LicenseAutoConfiguration {

    @Bean
    public LicenseInterceptor licenseInterceptor(AuthService authService) {
        return new LicenseInterceptor(authService);
    }

    @Bean
    public WebMvcConfigurer licenseWebMvcConfig(LicenseInterceptor licenseInterceptor) {
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(InterceptorRegistry registry) {
                registry.addInterceptor(licenseInterceptor)
                        .addPathPatterns("/**")
                        .excludePathPatterns(CommonConstants.EXCLUDE_URL);
            }
        };
    }
}
