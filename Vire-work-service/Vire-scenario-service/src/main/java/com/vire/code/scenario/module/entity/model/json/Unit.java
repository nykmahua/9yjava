package com.vire.code.scenario.module.entity.model.json;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class Unit {

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("显示名称")
    private String displayName;

}
