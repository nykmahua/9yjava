package com.vire.code.evaluate.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * <p>
 * 指标-评估数据关联 VO 实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:46
 */
@ApiModel(value = "指标-评估数据关联Vo对象", description = "指标-评估数据关联")
public class IndicatorDataRelationVo {

    /**
     * 指标节点ID
     */
    @ApiModelProperty("指标节点ID")
    private Integer indicatorNodeId;

    /**
     * 评估数据ID
     */
    @ApiModelProperty("评估数据ID")
    private Integer dataId;

    /**
     * 指标体系-数据集配置ID
     */
    @ApiModelProperty("指标体系-数据集配置ID")
    private Integer indicatorSystemScenarioId;

    public Integer getIndicatorNodeId() {
        return indicatorNodeId;
    }

    public IndicatorDataRelationVo setIndicatorNodeId(Integer indicatorNodeId) {
        this.indicatorNodeId = indicatorNodeId;
        return this;
    }

    public Integer getDataId() {
        return dataId;
    }

    public IndicatorDataRelationVo setDataId(Integer dataId) {
        this.dataId = dataId;
        return this;
    }

    public Integer getIndicatorSystemScenarioId() {
        return indicatorSystemScenarioId;
    }

    public IndicatorDataRelationVo setIndicatorSystemScenarioId(Integer indicatorSystemScenarioId) {
        this.indicatorSystemScenarioId = indicatorSystemScenarioId;
        return this;
    }

    @Override
    public String toString() {
        return "IndicatorDataRelation{" +
            "indicatorNodeId = " + indicatorNodeId +
            ", dataId = " + dataId +
            ", indicatorSystemScenarioId = " + indicatorSystemScenarioId +
        "}";
    }
}
