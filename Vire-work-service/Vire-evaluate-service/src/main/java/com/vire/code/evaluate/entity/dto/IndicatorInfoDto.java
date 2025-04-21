package com.vire.code.evaluate.entity.dto;

import java.util.Map;

/**
 * <p>
 *
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/18 13:55
 */
public class IndicatorInfoDto {
    private Integer id;

    /**
     * 名称
     */
    private String name;

    /**
     * 描述信息
     */
    private String description;

    /**
     * 指标等级：1、2、3级指标
     */
    private Integer level;

    /**
     * 0基础类型、1自定义类型
     */
    private Integer type;

    /**
     * 指标类型，静态指标0 动态指标1
     */
    private Integer indicatorType;

    /**
     * 指标自定义算子
     */
    private OperatorInfoDto indicatorOperatorDto;


    /**
     * 数据属性，json配置信息：包含type,min,max
     */
    private Map<String,Object> dataProperties;

    public Integer getId() {
        return id;
    }

    public IndicatorInfoDto setId(Integer id) {
        this.id = id;
        return this;
    }

    public String getName() {
        return name;
    }

    public IndicatorInfoDto setName(String name) {
        this.name = name;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public IndicatorInfoDto setDescription(String description) {
        this.description = description;
        return this;
    }

    public Integer getLevel() {
        return level;
    }

    public IndicatorInfoDto setLevel(Integer level) {
        this.level = level;
        return this;
    }

    public Integer getType() {
        return type;
    }

    public IndicatorInfoDto setType(Integer type) {
        this.type = type;
        return this;
    }

    public Integer getIndicatorType() {
        return indicatorType;
    }

    public IndicatorInfoDto setIndicatorType(Integer indicatorType) {
        this.indicatorType = indicatorType;
        return this;
    }

    public OperatorInfoDto getIndicatorOperatorDto() {
        return indicatorOperatorDto;
    }

    public IndicatorInfoDto setIndicatorOperatorDto(OperatorInfoDto indicatorOperatorDto) {
        this.indicatorOperatorDto = indicatorOperatorDto;
        return this;
    }

    public Map<String, Object> getDataProperties() {
        return dataProperties;
    }

    public IndicatorInfoDto setDataProperties(Map<String, Object> dataProperties) {
        this.dataProperties = dataProperties;
        return this;
    }
}
