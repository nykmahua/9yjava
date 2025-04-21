package com.vire.code.scenario.scenario.init;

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
@ConfigurationProperties(prefix = "remote.scenario")
@Data
public class RemoteScenarioInitProperties {

    private List<RemoteScenarioConfig> config;

    @Data
    public static class RemoteScenarioConfig {
        @ApiModelProperty(value = "案例名称")
        private String name;
        @ApiModelProperty(value = "案例组名称")
        private String groupName;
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
