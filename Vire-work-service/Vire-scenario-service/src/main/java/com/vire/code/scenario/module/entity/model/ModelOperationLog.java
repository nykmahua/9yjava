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
 * @date 2024-03-28 10:47:18
 */
@TableName("MODEL_OPERATION_LOG")
public class ModelOperationLog implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField("USER_ID")
    private Long userId;

    @TableField("MODEL_ID")
    private Long modelId;

    @TableField("OPERATION")
    private String operation;

    @TableField("DESCRIPTION")
    private String description;

    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    @TableField(value = "UPDATED_TIME", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    @TableField(value = "CREATED_BY", fill = FieldFill.INSERT)
    private String createdBy;

    @TableField(value = "UPDATED_BY", fill = FieldFill.INSERT_UPDATE)
    private String updatedBy;

    @TableField("UUID")
    private String uuid;

    public Long getId() {
        return id;
    }

    public ModelOperationLog setId(Long id) {
        this.id = id;
        return this;
    }

    public Long getUserId() {
        return userId;
    }

    public ModelOperationLog setUserId(Long userId) {
        this.userId = userId;
        return this;
    }

    public Long getModelId() {
        return modelId;
    }

    public ModelOperationLog setModelId(Long modelId) {
        this.modelId = modelId;
        return this;
    }

    public String getOperation() {
        return operation;
    }

    public ModelOperationLog setOperation(String operation) {
        this.operation = operation;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public ModelOperationLog setDescription(String description) {
        this.description = description;
        return this;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public ModelOperationLog setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
        return this;
    }

    public LocalDateTime getUpdatedTime() {
        return updatedTime;
    }

    public ModelOperationLog setUpdatedTime(LocalDateTime updatedTime) {
        this.updatedTime = updatedTime;
        return this;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public ModelOperationLog setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
        return this;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public ModelOperationLog setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
        return this;
    }

    public String getUuid() {
        return uuid;
    }

    public ModelOperationLog setUuid(String uuid) {
        this.uuid = uuid;
        return this;
    }

    @Override
    public String toString() {
        return "ModelOperationLog{" +
                "id = " + id +
                ", userId = " + userId +
                ", modelId = " + modelId +
                ", operation = " + operation +
                ", description = " + description +
                ", createdTime = " + createdTime +
                ", updatedTime = " + updatedTime +
                ", createdBy = " + createdBy +
                ", updatedBy = " + updatedBy +
                ", uuid = " + uuid +
                "}";
    }
}
