package com.vire.code.scenario.elevation.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("高程文件关联场景信息")
public class ElevationScenarioInfoVO {

    @ApiModelProperty("场景ID")
    private Long scenarioId;

    @ApiModelProperty("场景名称")
    private String scenarioName;
}
