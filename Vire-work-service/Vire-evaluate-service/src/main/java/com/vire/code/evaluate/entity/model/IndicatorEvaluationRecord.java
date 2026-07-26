package com.vire.code.evaluate.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

/**
 * <p>
 * 指标计算结果
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@TableName("ee_indicator_evaluation_record")
public class IndicatorEvaluationRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "ID",type = IdType.AUTO)
    private Integer id;

    /**
     * 评估记录ID
     */
    @TableField("RECORD_ID")
    private Integer recordId;

    /**
     * 指标体系节点ID
     */
    @TableField("INDICATOR_NODE_ID")
    private Integer indicatorNodeId;

    /**
     * 评估值
     */
    @TableField("EVALUATE_VALUE")
    private Double evaluateValue;

    /**
     * 目标值
     */
    @TableField("AIM_VALUE")
    private Double aimValue;

    /**
     * 评估指标等级
     */
    @TableField("RESULT_LEVEL")
    private Integer resultLevel;


    /**
     * 指标权重
     */
    @TableField("WEIGHT")
    private Double weight;

    /**
     * 指标灵敏度 权重乘以指标评估值
     */
    @TableField("SENSITIVE")
    private Double sensitive;

    @TableField("SCORE_JSON")
    private String scoreJson;

    public String getScoreJson() {
        return scoreJson;
    }

    public void setScoreJson(String scoreJson) {
        this.scoreJson = scoreJson;
    }

    public Integer getId() {
        return id;
    }

    public IndicatorEvaluationRecord setId(Integer id) {
        this.id = id;
        return this;
    }

    public Integer getRecordId() {
        return recordId;
    }

    public IndicatorEvaluationRecord setRecordId(Integer recordId) {
        this.recordId = recordId;
        return this;
    }

    public Integer getIndicatorNodeId() {
        return indicatorNodeId;
    }

    public IndicatorEvaluationRecord setIndicatorNodeId(Integer indicatorNodeId) {
        this.indicatorNodeId = indicatorNodeId;
        return this;
    }

    public Double getEvaluateValue() {
        return evaluateValue;
    }

    public IndicatorEvaluationRecord setEvaluateValue(Double evaluateValue) {
        this.evaluateValue = evaluateValue;
        return this;
    }

    public Double getAimValue() {
        return aimValue;
    }

    public IndicatorEvaluationRecord setAimValue(Double aimValue) {
        this.aimValue = aimValue;
        return this;
    }

    public Integer getResultLevel() {
        return resultLevel;
    }

    public IndicatorEvaluationRecord setResultLevel(Integer resultLevel) {
        this.resultLevel = resultLevel;
        return this;
    }

    public Double getWeight() {
        return weight;
    }

    public void setWeight(Double weight) {
        this.weight = weight;
    }

    public Double getSensitive() {
        return sensitive;
    }

    public void setSensitive(Double sensitive) {
        this.sensitive = sensitive;
    }

    @Override
    public String toString() {
        return "IndicatorEvaluationRecord{" +
                "id=" + id +
                ", recordId=" + recordId +
                ", indicatorNodeId=" + indicatorNodeId +
                ", evaluateValue=" + evaluateValue +
                ", aimValue=" + aimValue +
                ", resultLevel=" + resultLevel +
                ", weight=" + weight +
                ", sensitive=" + sensitive +
                '}';
    }
}
