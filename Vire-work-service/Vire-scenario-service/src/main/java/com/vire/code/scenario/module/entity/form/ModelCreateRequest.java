package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class ModelCreateRequest {

    @ApiModelProperty(value = "主键", required = true)
    @NotBlank(message = "名称不可为空")
    private String name;

    @ApiModelProperty(value = "类型", required = true)
    @NotBlank(message = "类型不可为空")
    private String type;

    @ApiModelProperty(value = "模板", required = true)
    @NotBlank(message = "模板不可为空")
    private String template;

    @ApiModelProperty(value = "作者")
    private String author;

    @ApiModelProperty("描述")
    private String description;

    @ApiModelProperty(value = "类型ID", required = true)
    @NotNull(message = "类型ID不可为空")
    private Long typeId;

}