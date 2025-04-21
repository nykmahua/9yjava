package com.vire.code.scenario.module.init;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author luohuanran@vire.cn
 * @date 2025/3/20 15:32
 */
@Component
@ConfigurationProperties(prefix = "remote.model-library")
@Data
public class RemoteModelInitProperties {

    private List<RemoteModelLibraryConfig> config;

    @Data
    public static class RemoteModelLibraryConfig {
        @ApiModelProperty(value = "模型库名称")
        private String name;
        @ApiModelProperty(value = "模型库英文名称")
        private String nameEn;
        @ApiModelProperty(value = "远程模型库地址")
        private String remoteUri;
        @ApiModelProperty(value = "模型库的访问令牌")
        private String accessToken;
        @ApiModelProperty(value = "模型库的分支")
        private String branch;
        @ApiModelProperty(value = "模型库子目录，非必填")
        private String subDir;
    }

}
