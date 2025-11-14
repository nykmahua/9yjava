package com.vire.code.scenario.module.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vire.code.scenario.common.typehandlers.ListTypeHandler;
import lombok.Data;

import java.util.List;

@TableName(value = "MM_PLAT_PARAM", autoResultMap = true)
@Data
public class PlatParam {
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
     * 单位
     */
    @TableField(value = "UNIT")
    private String unit;

    /**
     * 候选值
     */
    @TableField(value = "CANDIDATE_VALUES", typeHandler = ListTypeHandler.class)
    private List<String> candidateValues;

    /**
     * 平台类型ID
     */
    @TableField(value = "PLAT_TYPE_ID")
    private Long platTypeId;

    /**
     * 平台类型全局唯一标识符
     */
    @TableField(value = "PLAT_TYPE_UUID")
    private String platTypeUuid;

    /**
     * 描述
     */
    @TableField(value = "DESCRIPTION")
    private String description;

    /**
     * 候选单位
     */
    @TableField(value = "CANDIDATE_UNITS", typeHandler = ListTypeHandler.class)
    private List<String> candidateUnits;

    /**
     * 显示名称
     */
    @TableField(value = "DISPLAY_NAME")
    private String displayName;
}