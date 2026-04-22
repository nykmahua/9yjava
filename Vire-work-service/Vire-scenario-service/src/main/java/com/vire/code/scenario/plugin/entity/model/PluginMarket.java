package com.vire.code.scenario.plugin.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * <p>
 * 插件市场表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-14 10:23:39
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("PLUGIN_MARKET")
@ApiModel(value = "PluginMarket", description = "插件市场表实体类")
public class PluginMarket extends BaseEntity {

    /**
     * 名称
     */
    @ApiModelProperty("名称")
    @TableField("NAME")
    private String name;

    /**
     * 标识符
     */
    @ApiModelProperty("标识符")
    @TableField("SIGN")
    private String sign;

    /**
     * 图标
     */
    @ApiModelProperty("图标")
    @TableField("ICON")
    private String icon;

    /**
     * 是否启用
     */
    @ApiModelProperty("是否启用;0:未启用;1:已启用;2:隐藏启用按钮")
    @TableField("ENABLE")
    private String enable;

    /**
     * 描述
     */
    @ApiModelProperty("描述")
    @TableField("DESCRIPTION")
    private String description;

    /**
     * 发布时间
     */
    @ApiModelProperty("发布时间")
    @TableField("RELEASE_TIME")
    private LocalDateTime releaseTime;

    /**
     * 插件类型
     */
    @ApiModelProperty(value = "插件类型")
    @TableField("PLUGIN_TYPE")
    private String pluginType;

    @ApiModelProperty(value = "是否显示")
    @TableField("IS_VISIBLE")
    private String isVisible;

    @ApiModelProperty(value = "排序")
    @TableField("sort")
    private Integer sort;
}
