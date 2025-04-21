package com.vire.code.scenario.module.entity.vo.origin;

import com.vire.code.entity.vo.BaseQueryVo;
import io.swagger.annotations.ApiModel;

/**
 * <p>
 * VO 实体类
 * </p>
 *
 * @author vire
 * @since 2024-03-20 13:46:00
 */
@ApiModel(value = "Vo对象", description = "")
public class OriginModuleVo extends BaseQueryVo {

    private Long id;

    private String module;

    private String moduleCustomName;

    private String packageModule;

    private String extendsModule;

    private String likeModule;

    private String folderName;

    private String fileName;

    private Integer uniqueCode;

    private Integer parent;

    private Long modelCategoryId;

    private String modelCategoryName;

    private String state;

    private Byte isDeleted;

    private byte[] modelParamBlob;

    private byte[] icon;

    private byte[] templateJson;

    private String uuid;

    public Long getId() {
        return id;
    }

    public OriginModuleVo setId(Long id) {
        this.id = id;
        return this;
    }

    public String getModule() {
        return module;
    }

    public OriginModuleVo setModule(String module) {
        this.module = module;
        return this;
    }

    public String getModuleCustomName() {
        return moduleCustomName;
    }

    public OriginModuleVo setModuleCustomName(String moduleCustomName) {
        this.moduleCustomName = moduleCustomName;
        return this;
    }

    public String getPackageModule() {
        return packageModule;
    }

    public OriginModuleVo setPackageModule(String packageModule) {
        this.packageModule = packageModule;
        return this;
    }

    public String getExtendsModule() {
        return extendsModule;
    }

    public OriginModuleVo setExtendsModule(String extendsModule) {
        this.extendsModule = extendsModule;
        return this;
    }

    public String getLikeModule() {
        return likeModule;
    }

    public OriginModuleVo setLikeModule(String likeModule) {
        this.likeModule = likeModule;
        return this;
    }

    public String getFolderName() {
        return folderName;
    }

    public OriginModuleVo setFolderName(String folderName) {
        this.folderName = folderName;
        return this;
    }

    public String getFileName() {
        return fileName;
    }

    public OriginModuleVo setFileName(String fileName) {
        this.fileName = fileName;
        return this;
    }

    public Integer getUniqueCode() {
        return uniqueCode;
    }

    public OriginModuleVo setUniqueCode(Integer uniqueCode) {
        this.uniqueCode = uniqueCode;
        return this;
    }

    public Integer getParent() {
        return parent;
    }

    public OriginModuleVo setParent(Integer parent) {
        this.parent = parent;
        return this;
    }

    public Long getModelCategoryId() {
        return modelCategoryId;
    }

    public OriginModuleVo setModelCategoryId(Long modelCategoryId) {
        this.modelCategoryId = modelCategoryId;
        return this;
    }

    public String getModelCategoryName() {
        return modelCategoryName;
    }

    public OriginModuleVo setModelCategoryName(String modelCategoryName) {
        this.modelCategoryName = modelCategoryName;
        return this;
    }

    public String getState() {
        return state;
    }

    public OriginModuleVo setState(String state) {
        this.state = state;
        return this;
    }

    public Byte getIsDeleted() {
        return isDeleted;
    }

    public OriginModuleVo setIsDeleted(Byte isDeleted) {
        this.isDeleted = isDeleted;
        return this;
    }

    public byte[] getModelParamBlob() {
        return modelParamBlob;
    }

    public OriginModuleVo setModelParamBlob(byte[] modelParamBlob) {
        this.modelParamBlob = modelParamBlob;
        return this;
    }

    public byte[] getIcon() {
        return icon;
    }

    public OriginModuleVo setIcon(byte[] icon) {
        this.icon = icon;
        return this;
    }

    public byte[] getTemplateJson() {
        return templateJson;
    }

    public OriginModuleVo setTemplateJson(byte[] templateJson) {
        this.templateJson = templateJson;
        return this;
    }

    public String getUuid() {
        return uuid;
    }

    public OriginModuleVo setUuid(String uuid) {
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
