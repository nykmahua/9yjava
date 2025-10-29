package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ModelModifyRequest {

    @ApiModelProperty(value = "主键")
    private String name;

    @ApiModelProperty(value = "类型")
    private String type;

    @ApiModelProperty(value = "模板")
    private String template;

    @ApiModelProperty(value = "作者")
    private String author;

    @ApiModelProperty("描述")
    private String description;

}