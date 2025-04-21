package com.vire.code.evaluate.entity.form;

import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * <p>
 * 权重配置信息 编辑表单对象
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:47
 */
@ApiModel(value = "权重配置信息编辑表单对象", description = "权重配置信息编辑表单")
public class WeightAllocationEditForm implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;

    /**
     * 0人工；1专家；2AHP；3ADC；4模糊综合
     */
    @ApiModelProperty(value = "0人工；1专家；2AHP；3ADC；4模糊综合", required = false)
    private Integer type;

    /**
     * 配置信息
     */
    @ApiModelProperty(value = "配置信息", required = false)
    private String data;

    public Integer getId() {
        return id;
    }

    public WeightAllocationEditForm setId(Integer id) {
        this.id = id;
        return this;
    }

    public Integer getType() {
        return type;
    }

    public WeightAllocationEditForm setType(Integer type) {
        this.type = type;
        return this;
    }

    public String getData() {
        return data;
    }

    public WeightAllocationEditForm setData(String data) {
        this.data = data;
        return this;
    }

    @Override
    public String toString() {
        return "WeightAllocation{" +
            "id = " + id +
            ", type = " + type +
            ", data = " + data +
        "}";
    }
}
