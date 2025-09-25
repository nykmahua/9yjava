package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TemplateTypeCreateRequest {

    @ApiModelProperty(value = "名称", required = true)
    private String name;

    @ApiModelProperty(value = "显示名称", required = true)
    private String displayName;

    @ApiModelProperty("类型")
    private String type;

    @ApiModelProperty("描述")
    private String description;

}