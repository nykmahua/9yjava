package com.vire.code.evaluate.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 * <p>
 * 评估数据项信息 插入表单对象
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:46
 */
@ApiModel(value = "评估数据项信息插入表单对象", description = "评估数据项信息插入表单")
public class DataItemInfoAddForm implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 名称
     */
    @ApiModelProperty(value = "名称", required = false)
    private String name;

    /**
     * 数据类型，如double、int、string等，具体值统一标准即可
     */
    @ApiModelProperty(value = "数据类型，如double、int、string等，具体值统一标准即可", required = false)
    private String type;

    /**
     * 单位
     */
    @ApiModelProperty(value = "单位", required = false)
    private String unit;

    public String getName() {
        return name;
    }

    public DataItemInfoAddForm setName(String name) {
        this.name = name;
        return this;
    }

    public String getType() {
        return type;
    }

    public DataItemInfoAddForm setType(String type) {
        this.type = type;
        return this;
    }

    public String getUnit() {
        return unit;
    }

    public DataItemInfoAddForm setUnit(String unit) {
        this.unit = unit;
        return this;
    }

    @Override
    public String toString() {
        return "DataItemInfo{" +
            ", name = " + name +
            ", type = " + type +
            ", unit = " + unit +
        "}";
    }
}
