package com.vire.code.scenario.experiment.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class ExpParamVo {

    @ApiModelProperty(value = "ID")
    private Long id;

    @ApiModelProperty(value = "名称")
    private String name;

    @ApiModelProperty(value = "数据类型")
    private String type;

    @ApiModelProperty(value = "单位")
    private String unit;

    @ApiModelProperty(value = "描述")
    private String description;

}