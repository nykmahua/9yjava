package com.vire.code.scenario.experiment.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class ExpFactorCreateRequest {

    @NotBlank(message = "名称不可为空")
    @ApiModelProperty(value = "名称")
    private String name;

    @NotBlank(message = "宏不可为空")
    @ApiModelProperty(value = "宏")
    private String macro;

    @NotNull(message = "参数ID不可为空")
    @ApiModelProperty(value = "参数ID")
    private Long paramId;

    @NotNull(message = "方案ID不可为空")
    @ApiModelProperty(value = "方案ID")
    private Long schemeId;

    @NotBlank(message = "设计方法不可为空")
    @ApiModelProperty(value = "设计方法")
    private String designMethod;

    @ApiModelProperty(value = "最小值")
    private double minValue;

    @ApiModelProperty(value = "最大值")
    private double maxValue;

    @NotBlank(message = "水平数不可为空")
    @ApiModelProperty(value = "水平数")
    private int numberOfLevel;

}

