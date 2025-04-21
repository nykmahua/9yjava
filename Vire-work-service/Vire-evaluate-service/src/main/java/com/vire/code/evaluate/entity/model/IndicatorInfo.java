package com.vire.code.evaluate.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

/**
 * <p>
 * 指标信息实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@TableName("ee_indicator_info")
public class IndicatorInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "ID",type = IdType.AUTO)
    private Integer id;

    /**
     * 名称
     */
    @TableField("NAME")
    private String name;

    /**
     * 描述信息
     */
    @TableField("DESCRIPTION")
    private String description;

    /**
     * 指标等级：1、2、3级指标
     */
    @TableField("LEVEL")
    private Integer level;

    /**
     * 0基础类型、1自定义类型
     */
    @TableField("TYPE")
    private Integer type;

    /**
     * 指标类型，静态指标0 动态指标1
     */
    @TableField("INDICATOR_TYPE")
    private Integer indicatorType;

    /**
     * 指标自定义算子ID
     */
    @TableField("INDICATOR_OPERATOR_ID")
    private Integer indicatorOperatorId;


    /**
     * 数据属性，json配置信息：包含type,min,max
     */
    @TableField("DATA_PROPERTIES")
    private String dataProperties;


    public Integer getId() {
        return id;
    }

    public IndicatorInfo setId(Integer id) {
        this.id = id;
        return this;
    }

    public String getName() {
        return name;
    }

    public IndicatorInfo setName(String name) {
        this.name = name;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public IndicatorInfo setDescription(String description) {
        this.description = description;
        return this;
    }

    public Integer getLevel() {
        return level;
    }

    public IndicatorInfo setLevel(Integer level) {
        this.level = level;
        return this;
    }

    public Integer getType() {
        return type;
    }

    public IndicatorInfo setType(Integer type) {
        this.type = type;
        return this;
    }

    public Integer getIndicatorType() {
        return indicatorType;
    }

    public IndicatorInfo setIndicatorType(Integer indicatorType) {
        this.indicatorType = indicatorType;
        return this;
    }

    public String getDataProperties() {
        return dataProperties;
    }

    public IndicatorInfo setDataProperties(String dataProperties) {
        this.dataProperties = dataProperties;
        return this;
    }

    public Integer getIndicatorOperatorId() {
        return indicatorOperatorId;
    }

    public IndicatorInfo setIndicatorOperatorId(Integer indicatorOperatorId) {
        this.indicatorOperatorId = indicatorOperatorId;
        return this;
    }


    @Override
    public String toString() {
        return "IndicatorInfo{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", level=" + level +
                ", type=" + type +
                ", indicatorType=" + indicatorType +
                ", indicatorOperatorId=" + indicatorOperatorId +
                ", dataProperties='" + dataProperties + '\'' +
                '}';
    }
}
