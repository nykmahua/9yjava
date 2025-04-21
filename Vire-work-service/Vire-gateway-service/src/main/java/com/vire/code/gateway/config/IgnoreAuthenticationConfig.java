package com.vire.code.gateway.config;

import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;

/**
 * @author liaojc
 * @date 2024/8/28 13:41
 */
@Component
@ConfigurationProperties(prefix = "gate.ignore.authentication")
public class IgnoreAuthenticationConfig {

    private List<String> startWith = Arrays.asList("/oauth");


    public List<String> getStartWith() {
        return startWith;
    }

    public void setStartWith(List<String> startWith) {
        this.startWith = startWith;
    }

    public boolean containUrl(String url) {
        return startWith.stream().anyMatch(ignoreUrl -> url.startsWith(StringUtils.trim(ignoreUrl)));
    }
}
