package com.vire.code.task.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @author limeijin@vire.cn
 * @since 2025/2/18 16:04
 */
@ConfigurationProperties(prefix = "service-manage")
@Component
@Data
public class ServiceManageConfig {
    private RunEnv runEnv;
    private Map<String, String> serviceNameMap;

    private Info runnerService;
    private Info reviewService;
    private Info modelDevService;
    private Info evaluateService;
    private Info scenarioService;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    static public class Info {
        private String serviceName;
        private String workDir;
        private String startCmd;
        private String stopCmd;
        private String statusCmd;
    }

    public enum RunEnv {
        WINDOWS,
        LINUX,
        DOCKER,
        K8S,
    }

}
