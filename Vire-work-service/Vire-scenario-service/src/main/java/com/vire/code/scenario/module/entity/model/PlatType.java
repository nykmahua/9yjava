package com.vire.code.scenario.module.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;

@TableName(value = "MM_PLAT_TYPE")
@Data
public class PlatType {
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
    @Deprecated
    @TableField(value = "CATEGORY_LEVEL1")
    private String categoryLevel1;

    /**
     * 二级分类
     */
    @Deprecated
    @TableField(value = "CATEGORY_LEVEL2")
    private String categoryLevel2;

    /**
     * 三级分类
     */
    @Deprecated
    @TableField(value = "CATEGORY_LEVEL3")
    private String categoryLevel3;

    /**
     * 国家
     */
    @TableField(value = "STATE")
    private String state;

    /**
     * 阵营
     */
    @TableField(value = "SIDE")
    private String side;

    /**
     * 三维模型
     */
    @TableField(value = "MODEL_3D")
    private Long model3d;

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
     * 分类ID
     */
    @TableField(value = "CATEGORY_ID")
    private Long categoryId;

    /**
     * 分类全局唯一标识符
     */
    @TableField(value = "CATEGORY_UUID")
    private String categoryUuid;

    /**
     * 父级ID
     */
    @TableField(value = "PARENT_ID")
    private Long parentId;

    /**
     * 父级全局唯一标识符
     */
    @TableField(value = "PARENT_UUID")
    private String parentUuid;

    /**
     * 模板ID
     */
    @TableField(value = "TEMPLATE_ID")
    private Long templateId;

    /**
     * 模板全局唯一标识符
     */
    @TableField(value = "TEMPLATE_UUID")
    private String templateUuid;

    /**
     * 是否为模板
     */
    @TableField(value = "IS_TEMPLATE_TYPE")
    private Boolean templateType;

    @TableField(value = "CREATE_TIME", fill = FieldFill.INSERT)
    private Date createTime;

}