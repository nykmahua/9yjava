package com.vire.code.scenario.plugin.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 网页插件列表数据。
 */
@Data
public class WebPluginVO {

    @ApiModelProperty("插件ID")
    private Long id;

    @ApiModelProperty("插件名称")
    private String name;

    @ApiModelProperty("功能描述")
    private String description;

    @ApiModelProperty("文件名称")
    private String fileName;

    @ApiModelProperty("文件类型")
    private String fileType;

    @ApiModelProperty("是否加载")
    private Integer enabled;

    @ApiModelProperty("是否显示")
    private Integer visible;

    @ApiModelProperty("创建时间")
    private LocalDateTime createdTime;
}
