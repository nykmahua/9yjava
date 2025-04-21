package com.vire.code.evaluate.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

/**
 * <p>
 *  防战模型数据
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@TableName("ee_evaluation_data")
public class EvaluationData implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "ID",type = IdType.AUTO)
    private Integer id;

    /**
     * 仿真模型数据项ID
     */
    @TableField("EVALUATION_DATA_ID")
    private Integer evaluationDataId;

    /**
     * 时间
     */
    @TableField("TIME")
    private Double time;

    /**
     * 数据信息
     */
    @TableField("DATA")
    private Double data;

    public Integer getId() {
        return id;
    }

    public EvaluationData setId(Integer id) {
        this.id = id;
        return this;
    }

    public Integer getEvaluationDataId() {
        return evaluationDataId;
    }

    public EvaluationData setEvaluationDataId(Integer evaluationDataId) {
        this.evaluationDataId = evaluationDataId;
        return this;
    }

    public Double getTime() {
        return time;
    }

    public EvaluationData setTime(Double time) {
        this.time = time;
        return this;
    }

    public Double getData() {
        return data;
    }

    public EvaluationData setData(Double data) {
        this.data = data;
        return this;
    }

    @Override
    public String toString() {
        return "EvaluationData{" +
                "id=" + id +
                ", evaluationDataId=" + evaluationDataId +
                ", time=" + time +
                ", data=" + data +
                '}';
    }
}
