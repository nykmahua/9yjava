package com.vire.code.evaluate.entity.form;

import java.io.Serializable;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * <p>
 * 指标体系分类信息表 插入表单对象
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:46
 */
@ApiModel(value = "指标体系分类信息表插入表单对象", description = "指标体系分类信息表插入表单")
public class IndicatorSystemClassificationAddForm implements Serializable {

    private static final long serialVersionUID = 1L;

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

    public Integer getParentId() {
        return parentId;
    }

    public IndicatorSystemClassificationAddForm setParentId(Integer parentId) {
        this.parentId = parentId;
        return this;
    }

    public String getName() {
        return name;
    }

    public IndicatorSystemClassificationAddForm setName(String name) {
        this.name = name;
        return this;
    }

    @Override
    public String toString() {
        return "IndicatorSystemClassification{" +
            ", parentId = " + parentId +
            ", name = " + name +
        "}";
    }
}
