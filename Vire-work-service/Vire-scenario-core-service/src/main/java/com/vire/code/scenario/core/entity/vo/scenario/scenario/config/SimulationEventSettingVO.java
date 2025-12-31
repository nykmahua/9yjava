package com.vire.code.scenario.core.entity.vo.scenario.scenario.config;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class SimulationEventSettingVO {

    private String isAdd = "false";

    @ApiModelProperty(value = "属性名")
    private String name;

    @ApiModelProperty(value = "属性值")
    private String value;
}
