package com.vire.code.scenario.plugin.entity.form.market;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PluginMarketEditForm {

    @ApiModelProperty(value = "ID")
    private Long id;

    @ApiModelProperty(value = "描述")
    private String description;

    @ApiModelProperty(value = "是否启用;用于控制视图显示")
    private String enable;
}
