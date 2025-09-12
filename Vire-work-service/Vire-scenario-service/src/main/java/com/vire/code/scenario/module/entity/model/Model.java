package com.vire.code.scenario.module.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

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
     * 描述
     */
    @TableField(value = "DESCRIPTION")
    private String description;

}