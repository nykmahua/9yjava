package com.vire.code.evaluate.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.time.LocalDateTime;

/**
 * <p>
 * 指标体系计算结果 VO 实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:46
 */
@ApiModel(value = "指标体系计算结果Vo对象", description = "指标体系计算结果")
public class EvaluationRecordVo {

    private Integer id;

    /**
     * 指标体系ID
     */
    @ApiModelProperty("指标体系ID")
    private Integer indicatorSystemId;

    /**
     * 指标体系名称
     */
    @ApiModelProperty("指标体系名称")
    private String indicatorSystemName;

    /**
     * 评估数据名称
     */
    @ApiModelProperty("评估数据名称")
    private String recordDataName;

    /**
     * 关联想定名称
     */
    @ApiModelProperty("关联想定名称")
    private String scenarioName;

    /**
     * 指标体系配置ID
     */
    @ApiModelProperty("指标体系配置ID")
    private Integer configId;

    /**
     * 记录时间戳
     */
    @ApiModelProperty("评估时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime recordTime;

    /**
     * 0实时评估 1事后评估 2定时评估
     */
    @ApiModelProperty("0实时评估 1事后评估 2定时评估")
    private Integer type;

    /**
     * 评估用户id
     */
    @ApiModelProperty("评估用户id")
    private String runUserId;

    /**
     * 评估用户名
     */
    @ApiModelProperty("评估用户名")
    private String runUserName;


    public Integer getId() {
        return id;
    }

    public EvaluationRecordVo setId(Integer id) {
        this.id = id;
        return this;
    }

    public Integer getIndicatorSystemId() {
        return indicatorSystemId;
    }

    public EvaluationRecordVo setIndicatorSystemId(Integer indicatorSystemId) {
        this.indicatorSystemId = indicatorSystemId;
        return this;
    }

    public String getIndicatorSystemName() {
        return indicatorSystemName;
    }

    public EvaluationRecordVo setIndicatorSystemName(String indicatorSystemName) {
        this.indicatorSystemName = indicatorSystemName;
        return this;
    }

    public String getRecordDataName() {
        return recordDataName;
    }

    public EvaluationRecordVo setRecordDataName(String recordDataName) {
        this.recordDataName = recordDataName;
        return this;
    }

    public String getScenarioName() {
        return scenarioName;
    }

    public EvaluationRecordVo setScenarioName(String scenarioName) {
        this.scenarioName = scenarioName;
        return this;
    }

    public Integer getConfigId() {
        return configId;
    }

    public EvaluationRecordVo setConfigId(Integer configId) {
        this.configId = configId;
        return this;
    }

    public String getRunUserId() {
        return runUserId;
    }

    public EvaluationRecordVo setRunUserId(String runUserId) {
        this.runUserId = runUserId;
        return this;
    }

    public String getRunUserName() {
        return runUserName;
    }

    public EvaluationRecordVo setRunUserName(String runUserName) {
        this.runUserName = runUserName;
        return this;
    }

    public LocalDateTime getRecordTime() {
        return recordTime;
    }

    public EvaluationRecordVo setRecordTime(LocalDateTime recordTime) {
        this.recordTime = recordTime;
        return this;
    }

    public Integer getType() {
        return type;
    }

    public EvaluationRecordVo setType(Integer type) {
        this.type = type;
        return this;
    }

    @Override
    public String toString() {
        return "EvaluationRecordVo{" +
                "id=" + id +
                ", indicatorSystemId='" + indicatorSystemId + '\'' +
                ", indicatorSystemName='" + indicatorSystemName + '\'' +
                ", recordDataName='" + recordDataName + '\'' +
                ", scenarioName='" + scenarioName + '\'' +
                ", configId=" + configId +
                ", recordTime=" + recordTime +
                ", type=" + type +
                ", runUserId='" + runUserId + '\'' +
                ", runUserName='" + runUserName + '\'' +
                '}';
    }
}
