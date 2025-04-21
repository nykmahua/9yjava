package com.vire.code.evaluate.entity.dto;

import io.swagger.annotations.ApiModelProperty;

import java.util.Map;

/**
 * <p>
 * 算子信息DTO
 * </p>
 *
 * @author limeijin@vire.cn
 * @since 2024/7/18 13:47
 */
public class OperatorInfoDto {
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
     * 算子数据，暂定json
     */
    private Map<String, Object> data;


    public Integer getId() {
        return id;
    }

    public OperatorInfoDto setId(Integer id) {
        this.id = id;
        return this;
    }

    public String getName() {
        return name;
    }

    public OperatorInfoDto setName(String name) {
        this.name = name;
        return this;
    }

    public Integer getType() {
        return type;
    }

    public OperatorInfoDto setType(Integer type) {
        this.type = type;
        return this;
    }

    public Map<String, Object> getData() {
        return data;
    }

    public OperatorInfoDto setData(Map<String, Object> data) {
        this.data = data;
        return this;
    }
}
