package com.vire.code.scenario.plugin.entity.vo.market;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class PluginMarketVO {

    private Long id;

    @ApiModelProperty(value = "显示")
    private String label;

    @ApiModelProperty(value = "标识符")
    private String value;

    @ApiModelProperty(value = "图标")
    private String icon;

    @ApiModelProperty("是否启用")
    private String enable;

    @ApiModelProperty("描述")
    private String description;

    @ApiModelProperty("发布时间")
    private LocalDateTime releaseTime;

    @ApiModelProperty(value = "是否显示")
    private String isVisible;

    @ApiModelProperty(value = "是否显示卸载按钮")
    private Boolean isVisibleUnInstall = Boolean.FALSE;
}
