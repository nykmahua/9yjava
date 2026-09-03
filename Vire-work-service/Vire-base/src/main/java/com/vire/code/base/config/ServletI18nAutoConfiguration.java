package com.vire.code.base.config;

import com.vire.code.base.i18n.I18nMessageService;
import com.vire.code.base.i18n.I18nResponseBodyAdvice;
import org.springframework.boot.autoconfigure.AutoConfigureBefore;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.autoconfigure.web.servlet.WebMvcAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;

import java.util.Arrays;
import java.util.Locale;

/**
 * Servlet Web 服务的请求语言和统一响应配置。
 */
@Configuration
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@AutoConfigureBefore(WebMvcAutoConfiguration.class)
public class ServletI18nAutoConfiguration {

    @Bean(name = "localeResolver")
    @ConditionalOnMissingBean(name = "localeResolver")
    public LocaleResolver localeResolver() {
        AcceptHeaderLocaleResolver localeResolver = new AcceptHeaderLocaleResolver();
        localeResolver.setDefaultLocale(Locale.SIMPLIFIED_CHINESE);
        localeResolver.setSupportedLocales(Arrays.asList(
                Locale.SIMPLIFIED_CHINESE,
                Locale.CHINESE,
                Locale.US,
                Locale.ENGLISH,
                new Locale("ru", "RU"),
                new Locale("ru")
        ));
        return localeResolver;
    }

    @Bean
    @ConditionalOnMissingBean
    public I18nResponseBodyAdvice i18nResponseBodyAdvice(I18nMessageService i18nMessageService) {
        return new I18nResponseBodyAdvice(i18nMessageService);
    }
}
