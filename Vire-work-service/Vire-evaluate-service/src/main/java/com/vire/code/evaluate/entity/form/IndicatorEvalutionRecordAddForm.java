package com.vire.code.evaluate.entity.form;

import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * <p>
 * 指标数据项计算结果 插入表单对象
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:46
 */
@ApiModel(value = "指标数据项计算结果插入表单对象", description = "指标数据项计算结果插入表单")
public class IndicatorEvalutionRecordAddForm implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 评估记录ID
     */
    @ApiModelProperty(value = "评估记录ID", required = false)
    private Integer recordId;

    /**
     * 指标体系节点ID
     */
    @ApiModelProperty(value = "指标体系节点ID", required = false)
    private Integer indicatorNodeId;

    /**
     * 暂定json string数据
     */
    @ApiModelProperty(value = "暂定json string数据", required = false)
    private String data;

    public Integer getRecordId() {
        return recordId;
    }

    public IndicatorEvalutionRecordAddForm setRecordId(Integer recordId) {
        this.recordId = recordId;
        return this;
    }

    public Integer getIndicatorNodeId() {
        return indicatorNodeId;
    }

    public IndicatorEvalutionRecordAddForm setIndicatorNodeId(Integer indicatorNodeId) {
        this.indicatorNodeId = indicatorNodeId;
        return this;
    }

    public String getData() {
        return data;
    }

    public IndicatorEvalutionRecordAddForm setData(String data) {
        this.data = data;
        return this;
    }

    @Override
    public String toString() {
        return "IndicatorEvalutionRecord{" +
            ", recordId = " + recordId +
            ", indicatorNodeId = " + indicatorNodeId +
            ", data = " + data +
        "}";
    }
}
