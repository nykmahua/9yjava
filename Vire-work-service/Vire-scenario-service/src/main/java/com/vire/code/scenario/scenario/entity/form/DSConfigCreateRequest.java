package com.vire.code.scenario.scenario.entity.form;

import com.vire.code.scenario.scenario.entity.model.DistributedSimulationConfig;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class DSConfigCreateRequest {

    @ApiModelProperty(value = "DIS配置", required = true)
    @NotNull(message = "DIS配置不可为空")
    private DistributedSimulationConfig.DisInterface disInterface;

    @ApiModelProperty(value = "XIO配置", required = true)
    @NotNull(message = "XIO配置不可为空")
    private DistributedSimulationConfig.XioInterface xioInterface;

    @ApiModelProperty(value = "想定ID", required = true)
    @NotNull(message = "想定ID不可为空")
    private Long scenarioId;

    @ApiModelProperty(value = "启动文件", required = true)
    @NotNull(message = "启动文件不可为空")
    private String startupFile;

}
