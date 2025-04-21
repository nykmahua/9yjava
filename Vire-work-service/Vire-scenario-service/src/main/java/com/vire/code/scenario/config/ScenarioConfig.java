package com.vire.code.scenario.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.stereotype.Component;

/**
 * @author liaojc
 * @date 2024/8/29 11:38
 */
@Component
@ConfigurationProperties(prefix = "scenario")
@RefreshScope
@Data
public class ScenarioConfig {

    /**
     * 场景缓存时长
     */
    private int localCacheTtl = 60 * 60;

    private RecentConfig recent = new RecentConfig();

    @Data
    public static class RecentConfig {
        private Integer retainCount = 10;
    }

}
