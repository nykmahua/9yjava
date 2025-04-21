package com.vire.code.evaluate.entity.form;

import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * <p>
 * 指标-评估数据关联 编辑表单对象
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:46
 */
@ApiModel(value = "指标-评估数据关联编辑表单对象", description = "指标-评估数据关联编辑表单")
public class IndicatorDataRelationEditForm implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 指标节点ID
     */
    @ApiModelProperty(value = "指标节点ID", required = false)
    private Integer indicatorNodeId;

    /**
     * 评估数据ID
     */
    @ApiModelProperty(value = "评估数据ID", required = false)
    private Integer dataId;

    /**
     * 指标体系-数据集配置ID
     */
    @ApiModelProperty(value = "指标体系-数据集配置ID", required = false)
    private Integer indicatorSystemScenarioId;

    public Integer getIndicatorNodeId() {
        return indicatorNodeId;
    }

    public IndicatorDataRelationEditForm setIndicatorNodeId(Integer indicatorNodeId) {
        this.indicatorNodeId = indicatorNodeId;
        return this;
    }

    public Integer getDataId() {
        return dataId;
    }

    public IndicatorDataRelationEditForm setDataId(Integer dataId) {
        this.dataId = dataId;
        return this;
    }

    public Integer getIndicatorSystemScenarioId() {
        return indicatorSystemScenarioId;
    }

    public IndicatorDataRelationEditForm setIndicatorSystemScenarioId(Integer indicatorSystemScenarioId) {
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
