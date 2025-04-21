package com.vire.code.evaluate.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * <p>
 * 权重配置信息 VO 实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:47
 */
@ApiModel(value = "权重配置信息Vo对象", description = "权重配置信息")
public class WeightAllocationVo  {

    private Integer id;

    /**
     * 0人工；1专家；2AHP；3ADC；4模糊综合
     */
    @ApiModelProperty("0人工；1专家；2AHP；3ADC；4模糊综合")
    private Integer type;

    /**
     * 配置信息
     */
    @ApiModelProperty("配置信息")
    private List<WeightItemVo> dataVo;

    public Integer getId() {
        return id;
    }

    public WeightAllocationVo setId(Integer id) {
        this.id = id;
        return this;
    }

    public Integer getType() {
        return type;
    }

    public WeightAllocationVo setType(Integer type) {
        this.type = type;
        return this;
    }

    public List<WeightItemVo> getDataVo() {
        return dataVo;
    }

    public WeightAllocationVo setDataVo(List<WeightItemVo> dataVo) {
        this.dataVo = dataVo;
        return this;
    }

    @Override
    public String toString() {
        return "WeightAllocationVo{" +
                "id=" + id +
                ", type=" + type +
                ", dataVo=" + dataVo +
                '}';
    }
}
