package com.vire.code.scenario.core.entity.form.scenario.network;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <p>
 * 想定网络配置表修改请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-03 10:42:19
 */
@Data
@ApiModel(value = "ScenarioNetworkConfigEditRequest", description = "想定网络配置表修改请求")
public class ScenarioNetworkConfigEditRequest {

    @ApiModelProperty(value = "ID", required = true)
    @NotNull(message = "ID不能为空")
    private Long id;

    @ApiModelProperty(value = "想定ID",required = true)
    @NotNull(message = "想定ID不能为空")
    private Long scenarioId;

    @ApiModelProperty(value = "网络名称", required = true)
    @NotBlank(message = "网络名称不能为空")
    private String networkName;

    @ApiModelProperty(value = "网络类型", required = true)
    @NotBlank(message = "网络类型不能为空")
    private String networkType;

}
