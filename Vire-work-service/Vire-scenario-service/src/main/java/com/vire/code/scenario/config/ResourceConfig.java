package com.vire.code.scenario.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.nio.file.Paths;

/**
 * 文件数据存储目录
 *
 * @author luohuanran@vire.cn
 * @date 2024/12/16 9:41
 */
@ConfigurationProperties(prefix = "resource")
@Component
@Data
public class ResourceConfig {

    private String dir = "..\\scenario-data";

    public String genLocalResourceDataDir(String subDir) {
        return Paths.get(dir, subDir).toAbsolutePath().toString();
    }

    public String genLocalResourceDataFile(String fileName) {
        return Paths.get(dir, fileName).toAbsolutePath().toString();
    }
}
