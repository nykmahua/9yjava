package com.vire.code.scenario.module.entity.model;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 实体类
 * </p>
 *
 * @author vire
 * @date 2024-03-20 11:08:26
 */
@TableName("MODEL_SUBMODEL_RELATION")
public class ModelSubmodelRelation implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField("MODEL_ID")
    private Long modelId;

    @TableField("SUBMODEL_ID")
    private Long submodelId;

    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    @TableField(value = "UPDATED_TIME", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    @TableField(value = "CREATED_BY", fill = FieldFill.INSERT)
    private String createdBy;

    @TableField(value = "UPDATED_BY", fill = FieldFill.INSERT_UPDATE)
    private String updatedBy;

    @TableField("THE_SAME_MODELING_MODEL_ID")
    private Long theSameModelingModelId;

    @TableField("SUBMODEL_TYPE")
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

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public ModelSubmodelRelation setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
        return this;
    }

    public LocalDateTime getUpdatedTime() {
        return updatedTime;
    }

    public ModelSubmodelRelation setUpdatedTime(LocalDateTime updatedTime) {
        this.updatedTime = updatedTime;
        return this;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public ModelSubmodelRelation setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
        return this;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public ModelSubmodelRelation setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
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
                ", createdTime = " + createdTime +
                ", updatedTime = " + updatedTime +
                ", createdBy = " + createdBy +
                ", updatedBy = " + updatedBy +
                ", theSameModelingModelId = " + theSameModelingModelId +
                ", submodelType = " + submodelType +
                "}";
    }
}
