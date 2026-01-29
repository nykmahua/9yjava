package com.vire.code.scenario.plugin.entity.form.market;

import com.vire.code.base.constants.CommonConstants;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class PluginMarketSearchForm {

    @ApiModelProperty(value = "插件类型")
    @NotBlank(message = "插件类型不能为空")
    private String pluginType;

    @ApiModelProperty(value = "是否显示")
    private String isVisible;

    @ApiModelProperty(value = "插件名称")
    private String pluginName;
}
