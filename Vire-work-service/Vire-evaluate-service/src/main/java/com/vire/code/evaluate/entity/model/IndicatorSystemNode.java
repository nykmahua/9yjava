package com.vire.code.evaluate.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

/**
 * <p>
 * 指标体系节点实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:47
 */
@TableName("ee_indicator_system_node")
public class IndicatorSystemNode implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "ID", type = IdType.AUTO)
    private Integer id;

    /**
     * 名称
     */
    @TableField("NAME")
    private String name;

    /**
     * 父节点ID
     */
    @TableField("PARENT_ID")
    private Integer parentId;

    /**
     * 指标体系ID
     */
    @TableField("INDICATOR_SYSTEM_ID")
    private Integer indicatorSystemId;

    /**
     * 指标ID
     */
    @TableField("INDICATOR_ID")
    private Integer indicatorId;

    /**
     * 算子ID
     */
    @TableField("OPERATOR_ID")
    private Integer operatorId;

    /**
     * 权重配置ID
     */
    @TableField("WEIGHT_ALLOCATION_ID")
    private Integer weightAllocationId;

    /**
     * 数据属性，json配置信息：包含type,min,max
     */
    @TableField("PROPERTIES")
    private String properties;

    public Integer getId() {
        return id;
    }

    public IndicatorSystemNode setId(Integer id) {
        this.id = id;
        return this;
    }

    public String getName() {
        return name;
    }

    public IndicatorSystemNode setName(String name) {
        this.name = name;
        return this;
    }

    public Integer getParentId() {
        return parentId;
    }

    public IndicatorSystemNode setParentId(Integer parentId) {
        this.parentId = parentId;
        return this;
    }

    public Integer getIndicatorSystemId() {
        return indicatorSystemId;
    }

    public IndicatorSystemNode setIndicatorSystemId(Integer indicatorSystemId) {
        this.indicatorSystemId = indicatorSystemId;
        return this;
    }

    public Integer getIndicatorId() {
        return indicatorId;
    }

    public IndicatorSystemNode setIndicatorId(Integer indicatorId) {
        this.indicatorId = indicatorId;
        return this;
    }

    public Integer getOperatorId() {
        return operatorId;
    }

    public IndicatorSystemNode setOperatorId(Integer operatorId) {
        this.operatorId = operatorId;
        return this;
    }

    public Integer getWeightAllocationId() {
        return weightAllocationId;
    }

    public IndicatorSystemNode setWeightAllocationId(Integer weightAllocationId) {
        this.weightAllocationId = weightAllocationId;
        return this;
    }

    public String getProperties() {
        return properties;
    }

    public IndicatorSystemNode setProperties(String properties) {
        this.properties = properties;
        return this;
    }

    @Override
    public String toString() {
        return "IndicatorSystemNode{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", parentId=" + parentId +
                ", indicatorSystemId=" + indicatorSystemId +
                ", indicatorId=" + indicatorId +
                ", operatorId=" + operatorId +
                ", weightAllocationId=" + weightAllocationId +
                ", properties='" + properties + '\'' +
                '}';
    }
}
