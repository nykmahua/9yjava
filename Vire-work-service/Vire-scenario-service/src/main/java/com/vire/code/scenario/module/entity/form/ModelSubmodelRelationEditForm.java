package com.vire.code.scenario.module.entity.form;

import java.io.Serializable;

import io.swagger.annotations.ApiModel;

/**
 * <p>
 * 编辑表单对象
 * </p>
 *
 * @author vire
 * @since 2024-03-20 11:08:26
 */
@ApiModel(value = "ModelSubmodelRelationEditForm", description = "编辑表单")
public class ModelSubmodelRelationEditForm implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long modelId;

    private Long submodelId;

    private Long theSameModelingModelId;

    private String submodelType;

    public Long getId() {
        return id;
    }

    public ModelSubmodelRelationEditForm setId(Long id) {
        this.id = id;
        return this;
    }

    public Long getModelId() {
        return modelId;
    }

    public ModelSubmodelRelationEditForm setModelId(Long modelId) {
        this.modelId = modelId;
        return this;
    }

    public Long getSubmodelId() {
        return submodelId;
    }

    public ModelSubmodelRelationEditForm setSubmodelId(Long submodelId) {
        this.submodelId = submodelId;
        return this;
    }

    public Long getTheSameModelingModelId() {
        return theSameModelingModelId;
    }

    public ModelSubmodelRelationEditForm setTheSameModelingModelId(Long theSameModelingModelId) {
        this.theSameModelingModelId = theSameModelingModelId;
        return this;
    }

    public String getSubmodelType() {
        return submodelType;
    }

    public ModelSubmodelRelationEditForm setSubmodelType(String submodelType) {
        this.submodelType = submodelType;
        return this;
    }

    @Override
    public String toString() {
        return "ModelSubmodelRelation{" +
                "id = " + id +
                ", modelId = " + modelId +
                ", submodelId = " + submodelId +
                ", theSameModelingModelId = " + theSameModelingModelId +
                ", submodelType = " + submodelType +
                "}";
    }
}
