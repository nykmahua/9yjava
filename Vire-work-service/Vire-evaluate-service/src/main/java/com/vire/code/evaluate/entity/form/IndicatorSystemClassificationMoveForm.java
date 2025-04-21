package com.vire.code.evaluate.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * <p>
 * 指标体系分类信息表 指标体系分类信息表移动父级参数
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:46
 */
@ApiModel(value = "指标体系分类信息表移动父级参数", description = "指标体系分类信息表移动父级参数")
public class IndicatorSystemClassificationMoveForm implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 父分类id
     */
    @ApiModelProperty(value = "父分类id", required = false)
    @NotNull
    private Integer parentId;

    /**
     * 分类id
     */
    @ApiModelProperty(value = "分类id", required = false)
    private Integer classificationId;

    /**
     * 体系id
     */
    private Integer systemId;

    public Integer getParentId() {
        return parentId;
    }

    public IndicatorSystemClassificationMoveForm setParentId(Integer parentId) {
        this.parentId = parentId;
        return this;
    }

    public Integer getClassificationId() {
        return classificationId;
    }

    public IndicatorSystemClassificationMoveForm setClassificationId(Integer classificationId) {
        this.classificationId = classificationId;
        return this;
    }

    public Integer getSystemId() {
        return systemId;
    }

    public IndicatorSystemClassificationMoveForm setSystemId(Integer systemId) {
        this.systemId = systemId;
        return this;
    }

    @Override
    public String toString() {
        return "IndicatorSystemClassificationMoveForm{" +
                "parentId=" + parentId +
                ", classificationId=" + classificationId +
                ", systemId=" + systemId +
                '}';
    }
}
