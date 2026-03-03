package com.vire.code.scenario.core.entity.vo.scenario.network;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 想定网络平台设备表InfoVO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-03 10:42:20
 */
@Data
@ApiModel(value = "ScenarioNetworkPlatformInfoVO", description = "想定网络平台设备表InfoVO")
public class ScenarioNetworkPlatformInfoVO {

    /**
     * ID
     */
    @ApiModelProperty("ID")
    private Long id;

    /**
     * 网络ID
     */
    @ApiModelProperty("网络ID")
    private Long networkId;

    /**
     * 平台ID
     */
    @ApiModelProperty("平台ID")
    private Long platformId;

    /**
     * 组件ID
     */
    @ApiModelProperty("组件ID")
    private Long componentId;

    /**
     * 逻辑删除
     */
    @ApiModelProperty("逻辑删除")
    private String isDelete;

}
