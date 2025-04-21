package com.vire.code.scenario.module.entity.model;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * <p>
 * 实体类
 * </p>
 *
 * @author vire
 * @date 2024-03-20 13:46:00
 */
@TableName("EP_ORIGIN_MODULE")
public class OriginModule implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "ID")
    private Long id;

    @TableField("MODULE")
    private String module;

    @TableField("MODULE_CUSTOM_NAME")
    private String moduleCustomName;

    @TableField("PACKAGE_MODULE")
    private String packageModule;

    @TableField("EXTENDS_MODULE")
    private String extendsModule;

    @TableField("LIKE_MODULE")
    private String likeModule;

    @TableField("FOLDER_NAME")
    private String folderName;

    @TableField("FILE_NAME")
    private String fileName;

    @TableField("UNIQUE_CODE")
    private Integer uniqueCode;

    @TableField("PARENT")
    private Integer parent;

    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    @TableField(value = "UPDATED_TIME", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    @TableField(value = "CREATED_BY", fill = FieldFill.INSERT)
    private String createdBy;

    @TableField(value = "UPDATED_BY", fill = FieldFill.INSERT_UPDATE)
    private String updatedBy;

    @TableField("MODEL_CATEGORY_ID")
    private Long modelCategoryId;

    @TableField("MODEL_CATEGORY_NAME")
    private String modelCategoryName;

    @TableField("STATE")
    private String state;

    @TableField("IS_DELETED")
    private Byte isDeleted;

    @TableField("MODEL_PARAM_BLOB")
    private byte[] modelParamBlob;

    @TableField("ICON")
    private byte[] icon;

    @TableField("TEMPLATE_JSON")
    private byte[] templateJson;

    @TableField("UUID")
    private String uuid;

    public Long getId() {
        return id;
    }

    public OriginModule setId(Long id) {
        this.id = id;
        return this;
    }

    public String getModule() {
        return module;
    }

    public OriginModule setModule(String module) {
        this.module = module;
        return this;
    }

    public String getModuleCustomName() {
        return moduleCustomName;
    }

    public OriginModule setModuleCustomName(String moduleCustomName) {
        this.moduleCustomName = moduleCustomName;
        return this;
    }

    public String getPackageModule() {
        return packageModule;
    }

    public OriginModule setPackageModule(String packageModule) {
        this.packageModule = packageModule;
        return this;
    }

    public String getExtendsModule() {
        return extendsModule;
    }

    public OriginModule setExtendsModule(String extendsModule) {
        this.extendsModule = extendsModule;
        return this;
    }

    public String getLikeModule() {
        return likeModule;
    }

    public OriginModule setLikeModule(String likeModule) {
        this.likeModule = likeModule;
        return this;
    }

    public String getFolderName() {
        return folderName;
    }

    public OriginModule setFolderName(String folderName) {
        this.folderName = folderName;
        return this;
    }

    public String getFileName() {
        return fileName;
    }

    public OriginModule setFileName(String fileName) {
        this.fileName = fileName;
        return this;
    }

    public Integer getUniqueCode() {
        return uniqueCode;
    }

    public OriginModule setUniqueCode(Integer uniqueCode) {
        this.uniqueCode = uniqueCode;
        return this;
    }

    public Integer getParent() {
        return parent;
    }

    public OriginModule setParent(Integer parent) {
        this.parent = parent;
        return this;
    }

    public LocalDateTime getCreatedTime() {
        return createdTime;
    }

    public OriginModule setCreatedTime(LocalDateTime createdTime) {
        this.createdTime = createdTime;
        return this;
    }

    public LocalDateTime getUpdatedTime() {
        return updatedTime;
    }

    public OriginModule setUpdatedTime(LocalDateTime updatedTime) {
        this.updatedTime = updatedTime;
        return this;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public OriginModule setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
        return this;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public OriginModule setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
        return this;
    }

    public Long getModelCategoryId() {
        return modelCategoryId;
    }

    public OriginModule setModelCategoryId(Long modelCategoryId) {
        this.modelCategoryId = modelCategoryId;
        return this;
    }

    public String getModelCategoryName() {
        return modelCategoryName;
    }

    public OriginModule setModelCategoryName(String modelCategoryName) {
        this.modelCategoryName = modelCategoryName;
        return this;
    }

    public String getState() {
        return state;
    }

    public OriginModule setState(String state) {
        this.state = state;
        return this;
    }

    public Byte getIsDeleted() {
        return isDeleted;
    }

    public OriginModule setIsDeleted(Byte isDeleted) {
        this.isDeleted = isDeleted;
        return this;
    }

    public byte[] getModelParamBlob() {
        return modelParamBlob;
    }

    public OriginModule setModelParamBlob(byte[] modelParamBlob) {
        this.modelParamBlob = modelParamBlob;
        return this;
    }

    public byte[] getIcon() {
        return icon;
    }

    public OriginModule setIcon(byte[] icon) {
        this.icon = icon;
        return this;
    }

    public byte[] getTemplateJson() {
        return templateJson;
    }

    public OriginModule setTemplateJson(byte[] templateJson) {
        this.templateJson = templateJson;
        return this;
    }

    public String getUuid() {
        return uuid;
    }

    public OriginModule setUuid(String uuid) {
        this.uuid = uuid;
        return this;
    }

    @Override
    public String toString() {
        return "OriginModule{" +
                "id = " + id +
                ", module = " + module +
                ", moduleCustomName = " + moduleCustomName +
                ", packageModule = " + packageModule +
                ", extendsModule = " + extendsModule +
                ", likeModule = " + likeModule +
                ", folderName = " + folderName +
                ", fileName = " + fileName +
                ", uniqueCode = " + uniqueCode +
                ", parent = " + parent +
                ", createdTime = " + createdTime +
                ", updatedTime = " + updatedTime +
                ", createdBy = " + createdBy +
                ", updatedBy = " + updatedBy +
                ", modelCategoryId = " + modelCategoryId +
                ", modelCategoryName = " + modelCategoryName +
                ", state = " + state +
                ", isDeleted = " + isDeleted +
                ", modelParamBlob = " + modelParamBlob +
                ", icon = " + icon +
                ", templateJson = " + templateJson +
                ", uuid = " + uuid +
                "}";
    }
}
