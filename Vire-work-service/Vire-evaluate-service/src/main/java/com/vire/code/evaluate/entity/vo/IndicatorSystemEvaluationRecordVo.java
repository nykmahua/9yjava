package com.vire.code.evaluate.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * <p>
 *  VO 实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:47
 */
@ApiModel(value = "Vo对象", description = "")
public class IndicatorSystemEvaluationRecordVo {

    private Integer id;

    @ApiModelProperty("结果记录id")
    private Integer recordId;

    /**
     * 暂定json string数据
     */
    @ApiModelProperty("暂定json string数据")
    private String data;

    public Integer getId() {
        return id;
    }

    public IndicatorSystemEvaluationRecordVo setId(Integer id) {
        this.id = id;
        return this;
    }

    public Integer getRecordId() {
        return recordId;
    }

    public IndicatorSystemEvaluationRecordVo setRecordId(Integer recordId) {
        this.recordId = recordId;
        return this;
    }

    public String getData() {
        return data;
    }

    public IndicatorSystemEvaluationRecordVo setData(String data) {
        this.data = data;
        return this;
    }

    @Override
    public String toString() {
        return "IndicatorSystemEvalutionRecord{" +
            "id = " + id +
            ", recordId = " + recordId +
            ", data = " + data +
        "}";
    }
}
