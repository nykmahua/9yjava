package com.vire.code.scenario.plugin.entity.form.market;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class PluginMarketSearchForm {

    @ApiModelProperty(value = "插件类型")
    @NotBlank(message = "插件类型不能为空")
    private String pluginType;
}
