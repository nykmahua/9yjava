package com.vire.code.scenario.plugin.entity.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vire.code.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 想定编辑网页插件。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("WEB_PLUGIN")
@ApiModel(value = "WebPlugin", description = "想定编辑网页插件")
public class WebPlugin extends BaseEntity {

    @ApiModelProperty("插件名称")
    @TableField("NAME")
    private String name;

    @ApiModelProperty("功能描述")
    @TableField("DESCRIPTION")
    private String description;

    @ApiModelProperty("文件名称")
    @TableField("FILE_NAME")
    private String fileName;

    @ApiModelProperty("文件类型")
    @TableField("FILE_TYPE")
    private String fileType;

    @ApiModelProperty("MinIO文件ID")
    @TableField("FILE_ID")
    private Long fileId;

    @ApiModelProperty("是否加载")
    @TableField("ENABLED")
    private Integer enabled;

    @ApiModelProperty("是否显示")
    @TableField("VISIBLE")
    private Integer visible;
}
