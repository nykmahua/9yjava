package com.vire.code.evaluate.entity.form;

import com.vire.code.evaluate.entity.dto.WeightItemDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * <p>
 * 权重配置信息 保存表单对象
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:47
 */
@ApiModel(value = "权重配置信息保存表单对象", description = "权重配置信息保存表单")
public class WeightAllocationSaveForm implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 指标体系节点ID
     */
    @ApiModelProperty(value = "配置信息", required = true)
    @NotNull
    private Integer indicatorSystemNodeId;

    /**
     * 0人工；1专家；2AHP；3ADC；4模糊综合
     */
    @ApiModelProperty(value = "0人工；1专家；2AHP；3ADC；4模糊综合", required = true)
    @NotNull
    private Integer type;

    /**
     * 权重配置信息
     */
    @ApiModelProperty(value = "权重配置信息", required = true)
    @NotNull
    private List<WeightItemDto> data;

    public Integer getIndicatorSystemNodeId() {
        return indicatorSystemNodeId;
    }

    public WeightAllocationSaveForm setIndicatorSystemNodeId(Integer indicatorSystemNodeId) {
        this.indicatorSystemNodeId = indicatorSystemNodeId;
        return this;
    }

    public Integer getType() {
        return type;
    }

    public WeightAllocationSaveForm setType(Integer type) {
        this.type = type;
        return this;
    }

    public List<WeightItemDto> getData() {
        return data;
    }

    public WeightAllocationSaveForm setData(List<WeightItemDto> data) {
        this.data = data;
        return this;
    }

    @Override
    public String toString() {
        return "WeightAllocationSaveForm{" +
                "indicatorSystemNodeId=" + indicatorSystemNodeId +
                ", type=" + type +
                ", data=" + data +
                '}';
    }
}
