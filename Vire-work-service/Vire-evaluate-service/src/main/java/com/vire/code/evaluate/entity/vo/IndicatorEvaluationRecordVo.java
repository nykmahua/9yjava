package com.vire.code.evaluate.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.HashMap;
import java.util.Map;

/**
 * <p>
 * 指标数据项计算结果 VO 实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:46
 */
@ApiModel(value = "指标数据项计算结果Vo对象", description = "指标数据项计算结果")
public class IndicatorEvaluationRecordVo {

    private Integer id;

    /**
     * 评估记录ID
     */
    @ApiModelProperty("评估记录ID")
    private Integer recordId;

    /**
     * 指标体系节点ID
     */
    @ApiModelProperty("指标体系节点ID")
    private Integer indicatorNodeId;

    /**
     * 指标体系父节点ID
     */
    @ApiModelProperty("指标体系父节点ID")
    private Integer parentIndicatorNodeId;

    /**
     * 指标体系节点名称
     */
    @ApiModelProperty("指标体系节点Name")
    private String indicatorNodeName;

    /**
     * 指标体系节点名称
     */
    @ApiModelProperty("指标级别")
    private Integer indicatorLevel;

    /**
     * 评估值
     */
    @ApiModelProperty("评估值")
    private Double evaluateValue;

    /**
     * 目标值
     */
    @ApiModelProperty("目标值")
    private Double aimValue;

    /**
     * 评估指标等级
     */
    @ApiModelProperty("评估指标等级")
    private Integer resultLevel;

    /**
     * 评估指标等级
     */
    @ApiModelProperty("评估指标等级")
    private String resultLevelStr;

    /**
     * 指标权重
     */
    @ApiModelProperty("指标权重")
    private Double weight;

    /**
     * 指标灵敏度 权重乘以指标评估值
     */
    @ApiModelProperty("指标灵敏度 权重乘以指标评估值")
    private Double sensitive;

    private Map<String, Double> scoreMap = new HashMap<>();

    public Map<String, Double> getScoreMap() {
        return scoreMap;
    }

    public void setScoreMap(Map<String, Double> scoreMap) {
        this.scoreMap = scoreMap;
    }

    public Integer getId() {
        return id;
    }

    public IndicatorEvaluationRecordVo setId(Integer id) {
        this.id = id;
        return this;
    }

    public Integer getRecordId() {
        return recordId;
    }

    public IndicatorEvaluationRecordVo setRecordId(Integer recordId) {
        this.recordId = recordId;
        return this;
    }

    public Integer getIndicatorNodeId() {
        return indicatorNodeId;
    }

    public IndicatorEvaluationRecordVo setIndicatorNodeId(Integer indicatorNodeId) {
        this.indicatorNodeId = indicatorNodeId;
        return this;
    }

    public String getIndicatorNodeName() {
        return indicatorNodeName;
    }

    public IndicatorEvaluationRecordVo setIndicatorNodeName(String indicatorNodeName) {
        this.indicatorNodeName = indicatorNodeName;
        return this;
    }

    public Integer getIndicatorLevel() {
        return indicatorLevel;
    }

    public IndicatorEvaluationRecordVo setIndicatorLevel(Integer indicatorLevel) {
        this.indicatorLevel = indicatorLevel;
        return this;
    }

    public Double getEvaluateValue() {
        return evaluateValue;
    }

    public IndicatorEvaluationRecordVo setEvaluateValue(Double evaluateValue) {
        this.evaluateValue = evaluateValue;
        return this;
    }

    public Double getAimValue() {
        return aimValue;
    }

    public IndicatorEvaluationRecordVo setAimValue(Double aimValue) {
        this.aimValue = aimValue;
        return this;
    }

    public Integer getResultLevel() {
        return resultLevel;
    }

    public IndicatorEvaluationRecordVo setResultLevel(Integer resultLevel) {
        this.resultLevel = resultLevel;
        return this;
    }

    public String getResultLevelStr() {
        return resultLevelStr;
    }

    public IndicatorEvaluationRecordVo setResultLevelStr(String resultLevelStr) {
        this.resultLevelStr = resultLevelStr;
        return this;
    }

    public Integer getParentIndicatorNodeId() {
        return parentIndicatorNodeId;
    }

    public IndicatorEvaluationRecordVo setParentIndicatorNodeId(Integer parentIndicatorNodeId) {
        this.parentIndicatorNodeId = parentIndicatorNodeId;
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
        return "IndicatorEvaluationRecordVo{" +
                "id=" + id +
                ", recordId=" + recordId +
                ", indicatorNodeId=" + indicatorNodeId +
                ", parentIndicatorNodeId=" + parentIndicatorNodeId +
                ", indicatorNodeName='" + indicatorNodeName + '\'' +
                ", indicatorLevel=" + indicatorLevel +
                ", evaluateValue=" + evaluateValue +
                ", aimValue=" + aimValue +
                ", resultLevel=" + resultLevel +
                ", resultLevelStr='" + resultLevelStr + '\'' +
                ", weight=" + weight +
                ", sensitive=" + sensitive +
                '}';
    }
}
