package com.vire.code.evaluate.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.hibernate.validator.constraints.Range;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * <p>
 * 指标属性
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/16 16:34
 */
@ApiModel("指标属性")
public class SystemNodePropertiesDto {
    @ApiModelProperty("数据类型,double boolean")
    private String type;
    @ApiModelProperty("数据最小值")
    private BigDecimal min;
    @ApiModelProperty("数据最大值")
    private BigDecimal max;
    @ApiModelProperty("关联基础算子id")
    private Integer operatorId;
    @ApiModelProperty("目标值")
    @NotNull(message = "目标值不能为空")
    private BigDecimal aimValue;
    @ApiModelProperty("相关性 0正相关 1负相关")
    @Range(min = 0,max = 1)
    @NotNull(message = "相关性不能为空")
    private Integer correlation;

    public SystemNodePropertiesDto() {
    }

    public String getType() {
        return type;
    }

    public SystemNodePropertiesDto setType(String type) {
        this.type = type;
        return this;
    }

    public BigDecimal getMin() {
        return min;
    }

    public SystemNodePropertiesDto setMin(BigDecimal min) {
        this.min = min;
        return this;
    }

    public BigDecimal getMax() {
        return max;
    }

    public SystemNodePropertiesDto setMax(BigDecimal max) {
        this.max = max;
        return this;
    }

    public Integer getOperatorId() {
        return operatorId;
    }

    public SystemNodePropertiesDto setOperatorId(Integer operatorId) {
        this.operatorId = operatorId;
        return this;
    }

    public BigDecimal getAimValue() {
        return aimValue;
    }

    public SystemNodePropertiesDto setAimValue(BigDecimal aimValue) {
        this.aimValue = aimValue;
        return this;
    }

    public Integer getCorrelation() {
        return correlation;
    }

    public SystemNodePropertiesDto setCorrelation(Integer correlation) {
        this.correlation = correlation;
        return this;
    }
}
