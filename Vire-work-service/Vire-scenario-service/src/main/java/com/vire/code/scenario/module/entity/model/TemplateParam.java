package com.vire.code.scenario.module.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vire.code.scenario.common.typehandlers.ListTypeHandler;
import lombok.Data;

import java.util.List;


@TableName(value = "MM_TEMPLATE_PARAM", autoResultMap = true)
@Data
public class TemplateParam {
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
     * 候选值
     */
    @TableField(value = "CANDIDATE_VALUES", typeHandler = ListTypeHandler.class)
    private List<String> candidateValues;

    /**
     * 默认值
     */
    @TableField(value = "DEFAULT_VALUE")
    private String defaultValue;

    /**
     * 值类型
     */
    @TableField(value = "VALUE_TYPE")
    private String valueType;

    /**
     * 单位类型ID
     */
    @TableField(value = "UNIT_TYPE_ID")
    private Long unitTypeId;

    /**
     * 默认值单位
     */
    @TableField(value = "DEFAULT_VALUE_UNIT")
    private String defaultValueUnit;

    /**
     * 父ID
     */
    @TableField(value = "PARENT_ID")
    private Long parentId;

    /**
     * 模板类型ID
     */
    @TableField(value = "TYPE_ID")
    private Long typeId;

}