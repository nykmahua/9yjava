package com.vire.code.scenario.module.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@TableName(value = "MM_PLAT_CATEGORY", autoResultMap = true)
@Data
public class PlatCategory {
    /**
     * 主键
     */
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 全局标识符
     */
    @TableField(value = "UUID")
    private String uuid;

    /**
     * 名称
     */
    @TableField(value = "NAME")
    private String name;

    /**
     * 图标
     */
    @TableField(value = "ICON")
    private String icon;

    /**
     * 是否可见
     */
    @TableField(value = "VISIBLE")
    private boolean visible;

    /**
     * 父ID
     */
    @TableField(value = "PARENT_ID")
    private Long parentId;

    /**
     * 全局父级ID
     */
    @TableField(value = "PARENT_UUID")
    private String parentUuid;

}