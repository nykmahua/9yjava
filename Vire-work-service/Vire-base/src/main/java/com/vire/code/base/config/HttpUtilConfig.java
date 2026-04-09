package com.vire.code.base.config;

import com.vire.code.base.utils.HTTPUtils;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

@EnableConfigurationProperties(HTTPProperties.class)
public class HttpUtilConfig {

    @Bean
    public HTTPUtils httpUtils(HTTPProperties httpProperties) {
        return new HTTPUtils(httpProperties);
    }
}
