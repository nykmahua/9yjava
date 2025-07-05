package com.vire.code.evaluate.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * <p>
 * 指标体系节点 VO 实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:47
 */
@ApiModel(value = "指标体系节点Vo对象", description = "指标体系节点")
public class IndicatorSystemNodeVo {

    private Integer id;

    /**
     * 名称
     */
    @ApiModelProperty("名称")
    private String name;

    /**
     * 父节点ID
     */
    @ApiModelProperty("父节点ID")
    private Integer parentId;

    /**
     * 指标体系ID
     */
    @ApiModelProperty("指标体系ID")
    private Integer indicatorSystemId;

    /**
     * 指标ID
     */
    @ApiModelProperty("指标信息")
    private IndicatorInfoVo indicatorInfoVo;

    /**
     * 算子信息
     */
    @ApiModelProperty("算子ID")
    private Integer operatorId;

    /**
     * 算子名称
     */
    @ApiModelProperty("算子名称")
    private String operatorName;

    /**
     * 权重配置ID
     */
    @ApiModelProperty("权重配置信息")
    private WeightAllocationVo weightAllocationVo;

    /**
     * 数据属性，json配置信息：包含type,min,max
     */
    @ApiModelProperty("权重配置ID")
    private String properties;

    public String getOperatorName() {
        return operatorName;
    }

    public void setOperatorName(String operatorName) {
        this.operatorName = operatorName;
    }

    public Integer getId() {
        return id;
    }

    public IndicatorSystemNodeVo setId(Integer id) {
        this.id = id;
        return this;
    }

    public String getName() {
        return name;
    }

    public IndicatorSystemNodeVo setName(String name) {
        this.name = name;
        return this;
    }

    public Integer getParentId() {
        return parentId;
    }

    public IndicatorSystemNodeVo setParentId(Integer parentId) {
        this.parentId = parentId;
        return this;
    }

    public Integer getIndicatorSystemId() {
        return indicatorSystemId;
    }

    public IndicatorSystemNodeVo setIndicatorSystemId(Integer indicatorSystemId) {
        this.indicatorSystemId = indicatorSystemId;
        return this;
    }

    public IndicatorInfoVo getIndicatorInfoVo() {
        return indicatorInfoVo;
    }

    public IndicatorSystemNodeVo setIndicatorInfoVo(IndicatorInfoVo indicatorInfoVo) {
        this.indicatorInfoVo = indicatorInfoVo;
        return this;
    }

    public Integer getOperatorId() {
        return operatorId;
    }

    public IndicatorSystemNodeVo setOperatorId(Integer operatorId) {
        this.operatorId = operatorId;
        return this;
    }

    public WeightAllocationVo getWeightAllocationVo() {
        return weightAllocationVo;
    }

    public IndicatorSystemNodeVo setWeightAllocationVo(WeightAllocationVo weightAllocationVo) {
        this.weightAllocationVo = weightAllocationVo;
        return this;
    }

    public String getProperties() {
        return properties;
    }

    public IndicatorSystemNodeVo setProperties(String properties) {
        this.properties = properties;
        return this;
    }

    @Override
    public String toString() {
        return "IndicatorSystemNodeVo{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", parentId=" + parentId +
                ", indicatorSystemId=" + indicatorSystemId +
                ", indicatorInfoVo=" + indicatorInfoVo +
                ", operatorId=" + operatorId +
                ", weightAllocationVo=" + weightAllocationVo +
                ", properties='" + properties + '\'' +
                '}';
    }
}
