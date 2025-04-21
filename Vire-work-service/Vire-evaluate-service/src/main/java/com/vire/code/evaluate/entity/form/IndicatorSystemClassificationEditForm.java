package com.vire.code.evaluate.entity.form;

import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * <p>
 * 指标体系分类信息表 编辑表单对象
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:46
 */
@ApiModel(value = "指标体系分类信息表编辑表单对象", description = "指标体系分类信息表编辑表单")
public class IndicatorSystemClassificationEditForm implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 分类id
     */
    @NotNull(message = "主键不能为空")
    @Min(value = 1, message = "非法主键!")
    @ApiModelProperty(value = "主键", required = true)
    private Integer id;

    /**
     * 父分类id
     */
    @ApiModelProperty(value = "父分类id", required = false)
    private Integer parentId;

    /**
     * 名称
     */
    @ApiModelProperty(value = "名称", required = false)
    private String name;

    public Integer getId() {
        return id;
    }

    public IndicatorSystemClassificationEditForm setId(Integer id) {
        this.id = id;
        return this;
    }

    public Integer getParentId() {
        return parentId;
    }

    public IndicatorSystemClassificationEditForm setParentId(Integer parentId) {
        this.parentId = parentId;
        return this;
    }

    public String getName() {
        return name;
    }

    public IndicatorSystemClassificationEditForm setName(String name) {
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
