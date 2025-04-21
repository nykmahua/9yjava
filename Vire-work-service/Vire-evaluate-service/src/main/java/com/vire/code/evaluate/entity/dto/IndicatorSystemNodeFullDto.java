package com.vire.code.evaluate.entity.dto;

import com.vire.code.evaluate.entity.vo.WeightAllocationVo;

/**
 * <p>
 * 体系节点全数据DTO对象
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/18 13:38
 */
public class IndicatorSystemNodeFullDto {
    private Integer id;
    /**
     * 名称
     */
    private String name;

    /**
     * 父节点ID
     */
    private Integer parentId;

    /**
     * 指标体系ID
     */
    private Integer indicatorSystemId;

    /**
     * 指标信息
     */
    private IndicatorInfoDto indicatorInfoDto;

    /**
     * 基础算子
     */
    private OperatorInfoDto operatorInfoDto;

    /**
     * 权重配置ID
     */
    private WeightAllocationVo weightAllocationVo;

    /**
     * 数据属性，json配置信息：包含type,min,max
     */
    private SystemNodePropertiesDto propertiesDto;

    public Integer getId() {
        return id;
    }

    public IndicatorSystemNodeFullDto setId(Integer id) {
        this.id = id;
        return this;
    }

    public String getName() {
        return name;
    }

    public IndicatorSystemNodeFullDto setName(String name) {
        this.name = name;
        return this;
    }

    public Integer getParentId() {
        return parentId;
    }

    public IndicatorSystemNodeFullDto setParentId(Integer parentId) {
        this.parentId = parentId;
        return this;
    }

    public Integer getIndicatorSystemId() {
        return indicatorSystemId;
    }

    public IndicatorSystemNodeFullDto setIndicatorSystemId(Integer indicatorSystemId) {
        this.indicatorSystemId = indicatorSystemId;
        return this;
    }

    public IndicatorInfoDto getIndicatorInfoDto() {
        return indicatorInfoDto;
    }

    public IndicatorSystemNodeFullDto setIndicatorInfoDto(IndicatorInfoDto indicatorInfoDto) {
        this.indicatorInfoDto = indicatorInfoDto;
        return this;
    }

    public OperatorInfoDto getOperatorInfoDto() {
        return operatorInfoDto;
    }

    public IndicatorSystemNodeFullDto setOperatorInfoDto(OperatorInfoDto operatorInfoDto) {
        this.operatorInfoDto = operatorInfoDto;
        return this;
    }

    public WeightAllocationVo getWeightAllocationVo() {
        return weightAllocationVo;
    }

    public IndicatorSystemNodeFullDto setWeightAllocationVo(WeightAllocationVo weightAllocationVo) {
        this.weightAllocationVo = weightAllocationVo;
        return this;
    }

    public SystemNodePropertiesDto getPropertiesDto() {
        return propertiesDto;
    }

    public IndicatorSystemNodeFullDto setPropertiesDto(SystemNodePropertiesDto propertiesDto) {
        this.propertiesDto = propertiesDto;
        return this;
    }
}
