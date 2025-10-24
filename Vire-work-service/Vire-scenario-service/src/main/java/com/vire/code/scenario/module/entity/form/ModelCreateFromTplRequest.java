package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class ModelCreateFromTplRequest {

    @ApiModelProperty(value = "模板ID")
    private Long templateId;

    @ApiModelProperty(value = "主键")
    private String name;

    @ApiModelProperty(value = "类型")
    @NotBlank(message = "类型不可为空")
    private String type;

}