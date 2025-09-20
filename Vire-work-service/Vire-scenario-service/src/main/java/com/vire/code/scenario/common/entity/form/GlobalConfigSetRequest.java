package com.vire.code.scenario.common.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class GlobalConfigSetRequest {
    @ApiModelProperty(value = "配置项", required = true)
    @NotBlank(message = "配置项不可为空")
    private String key;

    @ApiModelProperty(value = "配置类型", required = true)
    @NotBlank(message = "配置类型不可为空")
    private String type;

    @ApiModelProperty("配置数据")
    private String config;
}
