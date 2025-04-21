package com.vire.code.evaluate.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

/**
 * <p>
 * 权重配置信息实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:47
 */
@TableName("ee_weight_allocation")
public class WeightAllocation implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "ID", type = IdType.AUTO)
    private Integer id;

    /**
     * 0人工；1专家；2AHP；3ADC；4模糊综合
     */
    @TableField("TYPE")
    private Integer type;

    /**
     * 配置信息
     */
    @TableField("DATA")
    private String data;

    public Integer getId() {
        return id;
    }

    public WeightAllocation setId(Integer id) {
        this.id = id;
        return this;
    }

    public Integer getType() {
        return type;
    }

    public WeightAllocation setType(Integer type) {
        this.type = type;
        return this;
    }

    public String getData() {
        return data;
    }

    public WeightAllocation setData(String data) {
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
