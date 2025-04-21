package com.vire.code.evaluate.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * <p>
 * 指标信息 VO 实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:46
 */
@ApiModel(value = "指标信息Vo对象", description = "指标信息")
public class IndicatorInfoVo {

    private Integer id;

    /**
     * 名称
     */
    @ApiModelProperty("名称")
    private String name;

    /**
     * 描述信息
     */
    @ApiModelProperty("描述信息")
    private String description;

    /**
     * 指标等级：1、2、3级指标
     */
    @ApiModelProperty("指标等级：1、2、3级指标")
    private Integer level;

    /**
     * 0基础类型、1自定义类型
     */
    @ApiModelProperty("0基础类型、1自定义类型")
    private Integer type;

    /**
     * 指标类型，静态指标0 动态指标1
     */
    @ApiModelProperty(value = "指标类型，静态指标0 动态指标1")
    private Integer indicatorType;

    /**
     * 指标自定义算子ID
     */
    @ApiModelProperty("指标自定义算子ID")
    private Integer indicatorOperatorId;

    /**
     * 指标自定义算子ID
     */
    @ApiModelProperty("指标自定义算子ID")
    private OperatorInfoVo indicatorOperator;

    public Integer getId() {
        return id;
    }

    public IndicatorInfoVo setId(Integer id) {
        this.id = id;
        return this;
    }

    public String getName() {
        return name;
    }

    public IndicatorInfoVo setName(String name) {
        this.name = name;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public IndicatorInfoVo setDescription(String description) {
        this.description = description;
        return this;
    }

    public Integer getLevel() {
        return level;
    }

    public IndicatorInfoVo setLevel(Integer level) {
        this.level = level;
        return this;
    }

    public Integer getType() {
        return type;
    }

    public IndicatorInfoVo setType(Integer type) {
        this.type = type;
        return this;
    }

    public Integer getIndicatorType() {
        return indicatorType;
    }

    public IndicatorInfoVo setIndicatorType(Integer indicatorType) {
        this.indicatorType = indicatorType;
        return this;
    }

    public Integer getIndicatorOperatorId() {
        return indicatorOperatorId;
    }

    public IndicatorInfoVo setIndicatorOperatorId(Integer indicatorOperatorId) {
        this.indicatorOperatorId = indicatorOperatorId;
        return this;
    }

    public OperatorInfoVo getIndicatorOperator() {
        return indicatorOperator;
    }

    public IndicatorInfoVo setIndicatorOperator(OperatorInfoVo indicatorOperator) {
        this.indicatorOperator = indicatorOperator;
        return this;
    }

    @Override
    public String toString() {
        return "IndicatorInfoVo{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", level=" + level +
                ", type=" + type +
                ", indicatorType=" + indicatorType +
                ", indicatorOperatorId=" + indicatorOperatorId +
                ", indicatorOperator=" + indicatorOperator +
                '}';
    }
}
