package com.vire.code.evaluate.entity.form;

import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * <p>
 * 算子信息 编辑表单对象
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:47
 */
@ApiModel(value = "算子信息编辑表单对象", description = "算子信息编辑表单")
public class OperatorInfoEditForm implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;

    /**
     * 名称
     */
    @ApiModelProperty(value = "名称", required = false)
    private String name;

    /**
     * 0基础类型、1自定义类型
     */
    @ApiModelProperty(value = "0基础类型、1自定义类型", required = false)
    private Integer type;

    /**
     * 算子数据，暂定json string
     */
    @ApiModelProperty(value = "算子数据，暂定json string", required = false)
    private String data;

    public Integer getId() {
        return id;
    }

    public OperatorInfoEditForm setId(Integer id) {
        this.id = id;
        return this;
    }

    public String getName() {
        return name;
    }

    public OperatorInfoEditForm setName(String name) {
        this.name = name;
        return this;
    }

    public Integer getType() {
        return type;
    }

    public OperatorInfoEditForm setType(Integer type) {
        this.type = type;
        return this;
    }

    public String getData() {
        return data;
    }

    public OperatorInfoEditForm setData(String data) {
        this.data = data;
        return this;
    }

    @Override
    public String toString() {
        return "OperatorInfo{" +
            "id = " + id +
            ", name = " + name +
            ", type = " + type +
            ", data = " + data +
        "}";
    }
}
