package com.vire.code.evaluate.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * <p>
 * 指标体系分类信息表 VO 实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:46
 */
@ApiModel(value = "指标体系分类信息表Vo对象", description = "指标体系分类信息表")
public class IndicatorSystemClassificationVo {

    /**
     * 分类id
     */
    @ApiModelProperty("分类id")
    private Integer id;

    /**
     * 父分类id
     */
    @ApiModelProperty("父分类id")
    private Integer parentId;

    /**
     * 名称
     */
    @ApiModelProperty("名称")
    private String name;

    public Integer getId() {
        return id;
    }

    public IndicatorSystemClassificationVo setId(Integer id) {
        this.id = id;
        return this;
    }

    public Integer getParentId() {
        return parentId;
    }

    public IndicatorSystemClassificationVo setParentId(Integer parentId) {
        this.parentId = parentId;
        return this;
    }

    public String getName() {
        return name;
    }

    public IndicatorSystemClassificationVo setName(String name) {
        this.name = name;
        return this;
    }

    @Override
    public String toString() {
        return "IndicatorSystemClassification{" +
            "id = " + id +
            ", parentId = " + parentId +
            ", name = " + name +
        "}";
    }
}
