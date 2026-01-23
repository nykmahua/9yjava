package com.vire.code.asset.center.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * <p>
 * 使用说明模块表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 14:44:22
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("INSTRUCTION_MODULE")
@ApiModel(value = "InstructionModule", description = "使用说明模块表实体类")
public class InstructionModule extends BaseEntity {

    /**
     * 模块名称
     */
    @ApiModelProperty("模块名称")
    @TableField("NAME")
    private String name;

    /**
     * 父ID
     */
    @ApiModelProperty("父ID")
    @TableField("PARENT_ID")
    private Long parentId;

    /**
     * 排序
     */
    @ApiModelProperty("排序")
    @TableField("SORT")
    private Integer sort;

    /**
     * 状态:1：启用；0禁用
     */
    @ApiModelProperty("状态:1：启用；0禁用")
    @TableField("STATUS")
    private Byte status;

    /**
     * 图标
     */
    @ApiModelProperty("图标")
    @TableField("ICON")
    private String icon;

    /**
     * 路由
     */
    @ApiModelProperty("路由")
    @TableField("ROUTE")
    private String route;

}
