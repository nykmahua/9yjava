package com.vire.code.scenario.core.entity.vo.scenario.scenario.group;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ScenarioGroupVO {

    @ApiModelProperty(value = "想定组ID")
    private Long id;

    @ApiModelProperty("想定组名称")
    private String scenarioGroupName;

    @ApiModelProperty("备注")
    private String remark;
}
