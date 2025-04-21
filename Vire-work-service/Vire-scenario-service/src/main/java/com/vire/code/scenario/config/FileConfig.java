package com.vire.code.scenario.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/16 9:41
 */
@ConfigurationProperties(prefix = "file")
@Component
@Data
public class FileConfig {

    /**
     * VCS服务是否为本地
     */
    private MinioConfig minio = new MinioConfig();

    @Data
    public static class MinioConfig {
        private boolean local;
        private String dataDir;
    }

    public boolean isLocalModel() {
        return minio.local;
    }

    public String getDataDir() {
        return minio.dataDir;
    }
}
