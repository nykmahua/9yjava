package com.vire.code.evaluate.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * <p>
 * 指标体系表 插入表单对象
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:46
 */
@ApiModel(value = "指标体系表插入表单对象", description = "指标体系表插入表单")
public class IndicatorSystemAddForm implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 名称
     */
    @ApiModelProperty(value = "名称", required = true)
    @NotBlank
    private String name;

    /**
     * 指标体系分类ID
     */
    @ApiModelProperty(value = "指标体系分类ID", required = true)
    @NotNull
    private Integer classificationId;

    /**
     * 描述信息
     */
    @ApiModelProperty(value = "描述信息", required = false)
    private String description;

    public String getName() {
        return name;
    }

    public IndicatorSystemAddForm setName(String name) {
        this.name = name;
        return this;
    }

    public Integer getClassificationId() {
        return classificationId;
    }

    public IndicatorSystemAddForm setClassificationId(Integer classificationId) {
        this.classificationId = classificationId;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public IndicatorSystemAddForm setDescription(String description) {
        this.description = description;
        return this;
    }

    @Override
    public String toString() {
        return "IndicatorSystem{" +
                ", name = " + name +
                ", classificationId = " + classificationId +
                ", description = " + description +
                "}";
    }
}
