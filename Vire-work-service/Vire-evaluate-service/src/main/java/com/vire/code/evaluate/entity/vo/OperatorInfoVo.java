package com.vire.code.evaluate.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * <p>
 * 算子信息 VO 实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:47
 */
@ApiModel(value = "算子信息Vo对象", description = "算子信息")
public class OperatorInfoVo {

    private Integer id;

    /**
     * 名称
     */
    @ApiModelProperty("名称")
    private String name;

    /**
     * 0基础类型、1自定义类型
     */
    @ApiModelProperty("0基础类型、1自定义类型")
    private Integer type;

    /**
     * 算子数据，暂定json string
     */
    @ApiModelProperty("算子数据，暂定json string")
    private String data;

    public Integer getId() {
        return id;
    }

    public OperatorInfoVo setId(Integer id) {
        this.id = id;
        return this;
    }

    public String getName() {
        return name;
    }

    public OperatorInfoVo setName(String name) {
        this.name = name;
        return this;
    }

    public Integer getType() {
        return type;
    }

    public OperatorInfoVo setType(Integer type) {
        this.type = type;
        return this;
    }

    public String getData() {
        return data;
    }

    public OperatorInfoVo setData(String data) {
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
