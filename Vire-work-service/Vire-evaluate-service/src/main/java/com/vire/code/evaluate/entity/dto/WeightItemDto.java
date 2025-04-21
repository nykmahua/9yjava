package com.vire.code.evaluate.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * <p>
 * 权重信息项
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/17 13:49
 */
@ApiModel("权重信息项")
public class WeightItemDto {
    @ApiModelProperty(value = "节点id", required = true)
    @NotNull
    private Integer nodeId;//节点id
    @ApiModelProperty(value = "节点权重", required = true)
    @NotNull
    private BigDecimal weight;//权重

    public Integer getNodeId() {
        return nodeId;
    }

    public WeightItemDto setNodeId(Integer nodeId) {
        this.nodeId = nodeId;
        return this;
    }

    public BigDecimal getWeight() {
        return weight;
    }

    public WeightItemDto setWeight(BigDecimal weight) {
        this.weight = weight;
        return this;
    }

    @Override
    public String toString() {
        return "WeightItemDto{" +
                "nodeId=" + nodeId +
                ", weight=" + weight +
                '}';
    }
}
