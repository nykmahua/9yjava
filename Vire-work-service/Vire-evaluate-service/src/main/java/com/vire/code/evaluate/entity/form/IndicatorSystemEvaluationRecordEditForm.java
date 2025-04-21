package com.vire.code.evaluate.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 * <p>
 *  编辑表单对象
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:47
 */
@ApiModel(value = "编辑表单对象", description = "编辑表单")
public class IndicatorSystemEvaluationRecordEditForm implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;

    private Integer recordId;

    /**
     * 暂定json string数据
     */
    @ApiModelProperty(value = "暂定json string数据", required = false)
    private String data;

    public Integer getId() {
        return id;
    }

    public IndicatorSystemEvaluationRecordEditForm setId(Integer id) {
        this.id = id;
        return this;
    }

    public Integer getRecordId() {
        return recordId;
    }

    public IndicatorSystemEvaluationRecordEditForm setRecordId(Integer recordId) {
        this.recordId = recordId;
        return this;
    }

    public String getData() {
        return data;
    }

    public IndicatorSystemEvaluationRecordEditForm setData(String data) {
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
