package com.vire.code.evaluate.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * <p>
 * 评估数据 VO 实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:46
 */
@ApiModel(value = "评估数据Vo对象", description = "评估数据")
public class EvaluationDataVo {

    private Integer id;

    /**
     * 评估数据信息ID
     */
    @ApiModelProperty("评估数据信息ID")
    private Integer evaluationDataId;

    /**
     * 时间
     */
    @ApiModelProperty("时间")
    private Double time;

    /**
     * 数据信息
     */
    @ApiModelProperty("数据信息")
    private Double data;

    public Integer getId() {
        return id;
    }

    public EvaluationDataVo setId(Integer id) {
        this.id = id;
        return this;
    }

    public Integer getEvaluationDataId() {
        return evaluationDataId;
    }

    public EvaluationDataVo setEvaluationDataId(Integer evaluationDataId) {
        this.evaluationDataId = evaluationDataId;
        return this;
    }

    public Double getTime() {
        return time;
    }

    public EvaluationDataVo setTime(Double time) {
        this.time = time;
        return this;
    }

    public Double getData() {
        return data;
    }

    public EvaluationDataVo setData(Double data) {
        this.data = data;
        return this;
    }

    @Override
    public String toString() {
        return "EvaluationDataVo{" +
                "id=" + id +
                ", evaluationDataId=" + evaluationDataId +
                ", time=" + time +
                ", data=" + data +
                '}';
    }
}
