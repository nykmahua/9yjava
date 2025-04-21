package com.vire.code.scenario.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/16 9:41
 */
@ConfigurationProperties(prefix = "vcs")
@Component
@Data
public class VcsConfig {

    /**
     * VCS服务是否为本地
     */
    private Boolean local;

    /**
     * VCS使用的目录
     */
    private String dir;
}
