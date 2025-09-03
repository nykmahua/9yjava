package com.vire.code.scenario.experiment.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class ExpSchemeVo {

    @ApiModelProperty(value = "ID")
    private Long id;

    @ApiModelProperty(value = "组名称")
    private String name;

    @ApiModelProperty(value = "设计方法")
    private String designMethod;

    @ApiModelProperty(value = "描述")
    private String description;

}