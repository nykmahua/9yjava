package com.vire.code.evaluate.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 数据集信息 插入表单对象
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:46
 */
@ApiModel(value = "数据集信息插入表单对象", description = "数据集信息插入表单")
public class DataSetInfoAddForm implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 想定ID，可为空
     */
    @ApiModelProperty(value = "想定ID，可为空", required = false)
    private Long scenarioId;

    /**
     * 开始时间
     */
    @ApiModelProperty(value = "开始时间", required = false)
    private LocalDateTime beginTime;

    /**
     * 结束时间
     */
    @ApiModelProperty(value = "结束时间", required = false)
    private LocalDateTime endTime;

    public Long getScenarioId() {
        return scenarioId;
    }

    public DataSetInfoAddForm setScenarioId(Long scenarioId) {
        this.scenarioId = scenarioId;
        return this;
    }

    public LocalDateTime getBeginTime() {
        return beginTime;
    }

    public DataSetInfoAddForm setBeginTime(LocalDateTime beginTime) {
        this.beginTime = beginTime;
        return this;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public DataSetInfoAddForm setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
        return this;
    }

    @Override
    public String toString() {
        return "DataSetInfo{" +
            ", scenarioId = " + scenarioId +
            ", beginTime = " + beginTime +
            ", endTime = " + endTime +
        "}";
    }
}
