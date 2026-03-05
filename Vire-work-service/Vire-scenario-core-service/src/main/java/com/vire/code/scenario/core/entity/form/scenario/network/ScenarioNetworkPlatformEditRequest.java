package com.vire.code.scenario.core.entity.form.scenario.network;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * <p>
 * 想定网络平台设备表修改请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-03 10:42:20
 */
@Data
@ApiModel(value = "ScenarioNetworkPlatformEditRequest", description = "想定网络平台设备表修改请求")
public class ScenarioNetworkPlatformEditRequest {

    @ApiModelProperty(value = "ID", required = true)
    @NotNull(message = "ID不能为空")
    private Long id;

    @ApiModelProperty(value = "想定ID",required = true)
    @NotNull(message = "想定ID不能为空")
    private Long scenarioId;

    @ApiModelProperty(value = "网络ID", required = true)
    @NotNull(message = "网络ID不能为空")
    private Long networkId;

    @ApiModelProperty(value = "平台ID", required = true)
    @NotNull(message = "平台ID不能为空")
    private Long platformId;

    @ApiModelProperty(value = "组件ID", required = true)
    @NotNull(message = "组件ID不能为空")
    private Long componentId;

}
