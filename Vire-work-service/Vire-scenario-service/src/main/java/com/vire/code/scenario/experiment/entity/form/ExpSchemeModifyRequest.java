package com.vire.code.scenario.experiment.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ExpSchemeModifyRequest {

    @ApiModelProperty(value = "组名称")
    private String name;

    @ApiModelProperty(value = "设计方法")
    private String designMethod;

    @ApiModelProperty(value = "描述")
    private String description;

}

