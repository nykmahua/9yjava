package com.vire.code.evaluate.entity.form;

import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * <p>
 * 指标体系表 编辑表单对象
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:46
 */
@ApiModel(value = "指标体系表编辑表单对象", description = "指标体系表编辑表单")
public class IndicatorSystemEditForm implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer id;

    /**
     * 名称
     */
    @ApiModelProperty(value = "名称", required = false)
    private String name;

    /**
     * 指标体系分类ID
     */
    @ApiModelProperty(value = "指标体系分类ID", required = false)
    private Integer classificationId;

    /**
     * 描述信息
     */
    @ApiModelProperty(value = "描述信息", required = false)
    private String description;

    public Integer getId() {
        return id;
    }

    public IndicatorSystemEditForm setId(Integer id) {
        this.id = id;
        return this;
    }

    public String getName() {
        return name;
    }

    public IndicatorSystemEditForm setName(String name) {
        this.name = name;
        return this;
    }

    public Integer getClassificationId() {
        return classificationId;
    }

    public IndicatorSystemEditForm setClassificationId(Integer classificationId) {
        this.classificationId = classificationId;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public IndicatorSystemEditForm setDescription(String description) {
        this.description = description;
        return this;
    }

    @Override
    public String toString() {
        return "IndicatorSystem{" +
            "id = " + id +
            ", name = " + name +
            ", classificationId = " + classificationId +
            ", description = " + description +
        "}";
    }
}
