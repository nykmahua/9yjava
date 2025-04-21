package com.vire.code.scenario.module.entity.form;

import java.io.Serializable;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <p>
 * 插入表单对象
 * </p>
 *
 * @author vire
 * @since 2024-03-20 11:08:26
 */
@ApiModel(value = "组件关系插入表单对象", description = "插入表单")
public class ModelSubmodelRelationAddForm implements Serializable {

    private static final long serialVersionUID = 1L;


    @ApiModelProperty(value = "模型id")
    @NotNull(message = "模型id不能为空")
    private Long modelId;


    @ApiModelProperty(value = "模型名称")
    @NotBlank(message = "模型名称不能为空")
    private String modelName;

    @ApiModelProperty(value = "型号化模型id")
    @NotNull(message = "型号化模型id不能为空")
    private Long theSameModelingModelId;
    @ApiModelProperty(value = "模型类型")
    @NotBlank(message = "模型类型不能为空")
    private String submodelType;

    public Long getModelId() {
        return modelId;
    }

    public ModelSubmodelRelationAddForm setModelId(Long modelId) {
        this.modelId = modelId;
        return this;
    }


    public Long getTheSameModelingModelId() {
        return theSameModelingModelId;
    }

    public ModelSubmodelRelationAddForm setTheSameModelingModelId(Long theSameModelingModelId) {
        this.theSameModelingModelId = theSameModelingModelId;
        return this;
    }

    public String getSubmodelType() {
        return submodelType;
    }

    public ModelSubmodelRelationAddForm setSubmodelType(String submodelType) {
        this.submodelType = submodelType;
        return this;
    }

    @Override
    public String toString() {
        return "ModelSubmodelRelation{" +
                ", modelId = " + modelId +
                ", theSameModelingModelId = " + theSameModelingModelId +
                ", submodelType = " + submodelType +
                "}";
    }

    public String getModelName() {
        return modelName;
    }

    public ModelSubmodelRelationAddForm setModelName(String modelName) {
        this.modelName = modelName;
        return this;
    }
}
