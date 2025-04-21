package com.vire.code.evaluate.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

/**
 * <p>
 * 实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:47
 */
@TableName("ee_indicator_system_evaluation_record")
public class IndicatorSystemEvaluationRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "ID",type = IdType.AUTO)
    private Integer id;

    @TableField("RECORD_ID")
    private Integer recordId;

    /**
     * 暂定json string数据
     */
    @TableField("DATA")
    private String data;

    public Integer getId() {
        return id;
    }

    public IndicatorSystemEvaluationRecord setId(Integer id) {
        this.id = id;
        return this;
    }

    public Integer getRecordId() {
        return recordId;
    }

    public IndicatorSystemEvaluationRecord setRecordId(Integer recordId) {
        this.recordId = recordId;
        return this;
    }

    public String getData() {
        return data;
    }

    public IndicatorSystemEvaluationRecord setData(String data) {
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
