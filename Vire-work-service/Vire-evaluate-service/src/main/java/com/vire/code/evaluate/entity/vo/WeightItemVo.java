package com.vire.code.evaluate.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;

/**
 * <p>
 *
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/17 18:38
 */
@ApiModel("权重项Vo")
public class WeightItemVo {
    @ApiModelProperty(value = "节点id", required = true)
    private Integer nodeId;//节点id
    @ApiModelProperty(value = "节点名称", required = true)
    private String name;//节点名称
    @ApiModelProperty(value = "节点权重", required = true)
    private BigDecimal weight;//权重

    public Integer getNodeId() {
        return nodeId;
    }

    public WeightItemVo setNodeId(Integer nodeId) {
        this.nodeId = nodeId;
        return this;
    }

    public String getName() {
        return name;
    }

    public WeightItemVo setName(String name) {
        this.name = name;
        return this;
    }

    public BigDecimal getWeight() {
        return weight;
    }

    public WeightItemVo setWeight(BigDecimal weight) {
        this.weight = weight;
        return this;
    }

    @Override
    public String toString() {
        return "WeightItemVo{" +
                "nodeId=" + nodeId +
                ", name='" + name + '\'' +
                ", weight=" + weight +
                '}';
    }
}
