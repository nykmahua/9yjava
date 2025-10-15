package com.vire.code.scenario.scenario.entity.form;

import com.vire.code.scenario.scenario.entity.model.DistributedSimulationConfig;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DSConfigModifyRequest {

    @ApiModelProperty(value = "DIS配置")
    private DistributedSimulationConfig.DisInterface disInterface;

    @ApiModelProperty(value = "XIO配置")
    private DistributedSimulationConfig.XioInterface xioInterface;

    @ApiModelProperty(value = "想定ID")
    private Long scenarioId;

    @ApiModelProperty(value = "启动文件")
    private String startupFile;

}
