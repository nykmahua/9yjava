package com.vire.code.scenario.module.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vire.code.scenario.common.typehandlers.ListTypeHandler;
import lombok.Data;

import java.util.List;

/**
 * 模型参数
 */
@TableName(value = "MM_MODEL_PARAM", autoResultMap = true)
@Data
public class ModelParam {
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
     * 值
     */
    @TableField(value = "VALUE")
    private String value;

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
     * 候选值
     */
    @TableField(value = "CANDIDATE_VALUES", typeHandler = ListTypeHandler.class)
    private List<String> candidateValues;

    /**
     * 单位
     */
    @TableField(value = "UNIT")
    private String unit;

    /**
     * 候选单位
     */
    @TableField(value = "CANDIDATE_UNITS", typeHandler = ListTypeHandler.class)
    private List<String> candidateUnits;

    /**
     * 描述
     */
    private String description;

    /**
     * 模型ID
     */
    @TableField(value = "MODEL_ID")
    private Long modelId;

    /**
     * 模型全局标识符
     */
    @TableField(value = "MODEL_UUID")
    private String modelUuId;

}