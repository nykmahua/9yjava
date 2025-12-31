package com.vire.code.scenario.core.feign.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class Behavior {

    @ApiModelProperty(value = "ID")
    private Long id;

    @ApiModelProperty(value = "行为名称")
    private String name;
}
