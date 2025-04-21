package com.vire.code.evaluate.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 数据集信息 编辑表单对象
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:46
 */
@ApiModel(value = "数据集信息编辑表单对象", description = "数据集信息编辑表单")
public class DataSetInfoEditForm implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;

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

    public Integer getId() {
        return id;
    }

    public DataSetInfoEditForm setId(Integer id) {
        this.id = id;
        return this;
    }

    public Long getScenarioId() {
        return scenarioId;
    }

    public DataSetInfoEditForm setScenarioId(Long scenarioId) {
        this.scenarioId = scenarioId;
        return this;
    }

    public LocalDateTime getBeginTime() {
        return beginTime;
    }

    public DataSetInfoEditForm setBeginTime(LocalDateTime beginTime) {
        this.beginTime = beginTime;
        return this;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public DataSetInfoEditForm setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
        return this;
    }

    @Override
    public String toString() {
        return "DataSetInfo{" +
            "id = " + id +
            ", scenarioId = " + scenarioId +
            ", beginTime = " + beginTime +
            ", endTime = " + endTime +
        "}";
    }
}
