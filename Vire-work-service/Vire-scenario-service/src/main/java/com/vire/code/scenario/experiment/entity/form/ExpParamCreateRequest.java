package com.vire.code.scenario.experiment.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class ExpParamCreateRequest {

    @NotBlank(message = "名称不可为空")
    @ApiModelProperty(value = "名称")
    private String name;

    @NotBlank(message = "数据类型不可为空")
    @ApiModelProperty(value = "数据类型")
    private String type;

    @ApiModelProperty(value = "单位")
    private String unit;

    @ApiModelProperty(value = "描述")
    private String description;

    @NotNull(message = "方案ID不可为空")
    @ApiModelProperty(value = "方案ID")
    private Long schemeId;

}

