package com.vire.code.scenario.plugin.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PluginArtifactUploadResponse {

    @ApiModelProperty(value = "插件制品ID")
    private Long id;

    @ApiModelProperty(value = "插件唯一标识")
    private String pluginId;

    @ApiModelProperty(value = "名称")
    private String name;

    @ApiModelProperty(value = "作者")
    private String author;

    @ApiModelProperty(value = "版本号")
    private String version;

    @ApiModelProperty(value = "描述")
    private String description;

}
