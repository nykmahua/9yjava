package com.vire.code.scenario.module.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;

/**
 * 模型
 */
@TableName(value = "MM_MODEL")
@Data
public class Model {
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
     * 模板
     */
    @TableField(value = "TEMPLATE")
    private String template;

    /**
     * 模板类型
     */
    @TableField(value = "TYPE")
    private String type;

    /**
     * 类型ID
     */
    @TableField(value = "TYPE_ID")
    private Long typeId;

    /**
     * 作者
     */
    @TableField(value = "AUTHOR")
    private String author;

    /**
     * 描述
     */
    @TableField(value = "DESCRIPTION")
    private String description;

    /**
     * 创建时间
     */
    @TableField(value = "CREATE_TIME", fill = FieldFill.INSERT)
    private Date createTime;

    /**
     * 模板ID
     */
    @TableField(value = "TEMPLATE_ID")
    private Long templateId;

    /**
     * 是否为模板
     */
    @TableField(value = "IS_TEMPLATE_TYPE")
    private boolean templateType;

}