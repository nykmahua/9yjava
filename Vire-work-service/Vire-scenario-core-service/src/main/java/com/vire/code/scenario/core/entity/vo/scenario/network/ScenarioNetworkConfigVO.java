package com.vire.code.scenario.core.entity.vo.scenario.network;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * <p>
 * 想定网络配置表VO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-03 10:42:19
 */
@Data
@ApiModel(value = "ScenarioNetworkConfigVO", description = "想定网络配置表VO类")
public class ScenarioNetworkConfigVO {

    /**
     * ID
     */
    @ApiModelProperty("ID")
    private Long id;

    /**
     * 网络名称
     */
    @ApiModelProperty("网络名称")
    private String networkName;

    /**
     * 网络类型
     */
    @ApiModelProperty("网络类型")
    private String networkType;

    /**
     * 平台设备集合
     */
    @ApiModelProperty(value = "平台设备集合")
    private List<ScenarioNetworkPlatformInfoVO> networkPlatformInfoList;

    @Data
    public static class ScenarioNetworkPlatformInfoVO {

        @ApiModelProperty(value = "平台ID")
        private Long platformId;

        @ApiModelProperty(value = "组件ID")
        private Long componentId;

        @ApiModelProperty(value = "平台名称")
        private String platformName;

        @ApiModelProperty(value = "组件名称")
        private String componentName;

    }
}
