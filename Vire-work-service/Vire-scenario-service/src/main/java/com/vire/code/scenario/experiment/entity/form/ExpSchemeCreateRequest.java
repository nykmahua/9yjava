package com.vire.code.scenario.experiment.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ExpSchemeCreateRequest {

    @NotBlank(message = "组名称不可为空")
    @ApiModelProperty(value = "组名称")
    private String name;

    @NotBlank(message = "设计方法不可为空")
    @ApiModelProperty(value = "设计方法")
    private String designMethod;

    @ApiModelProperty(value = "描述")
    private String description;

}

