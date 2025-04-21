package com.vire.code.base.feign.entity.model;

import java.io.Serializable;

/**
 * <p>
 * 实体类
 * </p>
 *
 * @author vire
 * @date 2024-03-20 11:08:26
 */
public class ModelSubmodelRelation implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long modelId;

    private Long submodelId;

    private Long theSameModelingModelId;

    private String submodelType;

    public Long getId() {
        return id;
    }

    public ModelSubmodelRelation setId(Long id) {
        this.id = id;
        return this;
    }

    public Long getModelId() {
        return modelId;
    }

    public ModelSubmodelRelation setModelId(Long modelId) {
        this.modelId = modelId;
        return this;
    }

    public Long getSubmodelId() {
        return submodelId;
    }

    public ModelSubmodelRelation setSubmodelId(Long submodelId) {
        this.submodelId = submodelId;
        return this;
    }

    public Long getTheSameModelingModelId() {
        return theSameModelingModelId;
    }

    public ModelSubmodelRelation setTheSameModelingModelId(Long theSameModelingModelId) {
        this.theSameModelingModelId = theSameModelingModelId;
        return this;
    }

    public String getSubmodelType() {
        return submodelType;
    }

    public ModelSubmodelRelation setSubmodelType(String submodelType) {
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
