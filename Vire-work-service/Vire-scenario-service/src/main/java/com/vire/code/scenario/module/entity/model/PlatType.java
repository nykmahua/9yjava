package com.vire.code.scenario.module.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@TableName(value = "MM_PLAT_TYPE")
@Data
public class PlatType {
    /**
     * 主键
     */
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 名称
     */
    @TableField(value = "NAME")
    private String name;

    /**
     * 显示名称
     */
    @TableField(value = "DISPLAY_NAME")
    private String displayName;

    /**
     * 模板
     */
    @TableField(value = "TEMPLATE")
    private String template;

    /**
     * 图像文件ID
     */
    @TableField(value = "IMAGE")
    private Long image;

    /**
     * 一级分类
     */
    @TableField(value = "CATEGORY_LEVEL1")
    private String categoryLevel1;

    /**
     * 二级分类
     */
    @TableField(value = "CATEGORY_LEVEL2")
    private String categoryLevel2;

    /**
     * 三级分类
     */
    @TableField(value = "CATEGORY_LEVEL3")
    private String categoryLevel3;

    /**
     * 国家
     */
    @TableField(value = "STATE")
    private String state;

    /**
     * 标号
     */
    @TableField(value = "SYMBOL")
    private String symbol;

    /**
     * 描述
     */
    @TableField(value = "DESCRIPTION")
    private String description;

    /**
     * 作者
     */
    @TableField(value = "AUTHOR")
    private String author;

    /**
     * 父级ID
     */
    @TableField(value = "PARENT_ID")
    private Long parentId;

}