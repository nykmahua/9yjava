package com.vire.code.base.feign.entity.model;

import java.io.Serializable;

/**
 * <p>
 * 实体类
 * </p>
 *
 * @author vire
 * @date 2024-03-20 13:46:01
 */
public class ParaModule implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String module;

    private String moduleCustomName;

    private String packageModule;

    private String extendsModule;

    private String type;

    private String parentModel;

    private String classification;

    private String moduleType;

    private String author;

    private String version;

    private Integer uniqueCode;

    private Integer parent;

    private String described;

    private Integer isDeleted;

    private String state;

    private Integer isCurUseVersion;

    private String modelInternalLinkBlob;

    private String icon;

    private String uuid;

    private String sourceVersionUuid;

    private Long templateId;

    private String side;

    private String ref;

    private String similarityComp;

    private String similarityPerform;

    private String similarityProc;

    private String similarityWar;

    private String similarityTotal;

    private String image;

    private String resources2d;

    private String resources3d;

    public Long getId() {
        return id;
    }

    public ParaModule setId(Long id) {
        this.id = id;
        return this;
    }

    public String getModule() {
        return module;
    }

    public ParaModule setModule(String module) {
        this.module = module;
        return this;
    }

    public String getModuleCustomName() {
        return moduleCustomName;
    }

    public ParaModule setModuleCustomName(String moduleCustomName) {
        this.moduleCustomName = moduleCustomName;
        return this;
    }

    public String getPackageModule() {
        return packageModule;
    }

    public ParaModule setPackageModule(String packageModule) {
        this.packageModule = packageModule;
        return this;
    }

    public String getExtendsModule() {
        return extendsModule;
    }

    public ParaModule setExtendsModule(String extendsModule) {
        this.extendsModule = extendsModule;
        return this;
    }

    public String getType() {
        return type;
    }

    public ParaModule setType(String type) {
        this.type = type;
        return this;
    }

    public String getParentModel() {
        return parentModel;
    }

    public ParaModule setParentModel(String parentModel) {
        this.parentModel = parentModel;
        return this;
    }

    public String getClassification() {
        return classification;
    }

    public ParaModule setClassification(String classification) {
        this.classification = classification;
        return this;
    }

    public String getModuleType() {
        return moduleType;
    }

    public ParaModule setModuleType(String moduleType) {
        this.moduleType = moduleType;
        return this;
    }

    public String getAuthor() {
        return author;
    }

    public ParaModule setAuthor(String author) {
        this.author = author;
        return this;
    }

    public String getVersion() {
        return version;
    }

    public ParaModule setVersion(String version) {
        this.version = version;
        return this;
    }

    public Integer getUniqueCode() {
        return uniqueCode;
    }

    public ParaModule setUniqueCode(Integer uniqueCode) {
        this.uniqueCode = uniqueCode;
        return this;
    }

    public Integer getParent() {
        return parent;
    }

    public ParaModule setParent(Integer parent) {
        this.parent = parent;
        return this;
    }

    public String getDescribed() {
        return described;
    }

    public ParaModule setDescribed(String described) {
        this.described = described;
        return this;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public ParaModule setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
        return this;
    }

    public String getState() {
        return state;
    }

    public ParaModule setState(String state) {
        this.state = state;
        return this;
    }

    public Integer getIsCurUseVersion() {
        return isCurUseVersion;
    }

    public ParaModule setIsCurUseVersion(Integer isCurUseVersion) {
        this.isCurUseVersion = isCurUseVersion;
        return this;
    }

    public String getModelInternalLinkBlob() {
        return modelInternalLinkBlob;
    }

    public ParaModule setModelInternalLinkBlob(String modelInternalLinkBlob) {
        this.modelInternalLinkBlob = modelInternalLinkBlob;
        return this;
    }

    public String getIcon() {
        return icon;
    }

    public ParaModule setIcon(String icon) {
        this.icon = icon;
        return this;
    }

    public String getUuid() {
        return uuid;
    }

    public ParaModule setUuid(String uuid) {
        this.uuid = uuid;
        return this;
    }

    public String getSourceVersionUuid() {
        return sourceVersionUuid;
    }

    public ParaModule setSourceVersionUuid(String sourceVersionUuid) {
        this.sourceVersionUuid = sourceVersionUuid;
        return this;
    }

    public Long getTemplateId() {
        return templateId;
    }

    public ParaModule setTemplateId(Long templateId) {
        this.templateId = templateId;
        return this;
    }

    public String getSide() {
        return side;
    }

    public ParaModule setSide(String side) {
        this.side = side;
        return this;
    }

    public String getRef() {
        return ref;
    }

    public ParaModule setRef(String ref) {
        this.ref = ref;
        return this;
    }

    public String getSimilarityComp() {
        return similarityComp;
    }

    public ParaModule setSimilarityComp(String similarityComp) {
        this.similarityComp = similarityComp;
        return this;
    }

    public String getSimilarityPerform() {
        return similarityPerform;
    }

    public ParaModule setSimilarityPerform(String similarityPerform) {
        this.similarityPerform = similarityPerform;
        return this;
    }

    public String getSimilarityProc() {
        return similarityProc;
    }

    public ParaModule setSimilarityProc(String similarityProc) {
        this.similarityProc = similarityProc;
        return this;
    }

    public String getSimilarityWar() {
        return similarityWar;
    }

    public ParaModule setSimilarityWar(String similarityWar) {
        this.similarityWar = similarityWar;
        return this;
    }

    public String getSimilarityTotal() {
        return similarityTotal;
    }

    public ParaModule setSimilarityTotal(String similarityTotal) {
        this.similarityTotal = similarityTotal;
        return this;
    }

    public String getImage() {
        return image;
    }

    public ParaModule setImage(String image) {
        this.image = image;
        return this;
    }

    public String getResources2d() {
        return resources2d;
    }

    public ParaModule setResources2d(String resources2d) {
        this.resources2d = resources2d;
        return this;
    }

    public String getResources3d() {
        return resources3d;
    }

    public ParaModule setResources3d(String resources3d) {
        this.resources3d = resources3d;
        return this;
    }

    @Override
    public String toString() {
        return "ParaModule{" +
                "id = " + id +
                ", module = " + module +
                ", moduleCustomName = " + moduleCustomName +
                ", packageModule = " + packageModule +
                ", extendsModule = " + extendsModule +
                ", type = " + type +
                ", parentModel = " + parentModel +
                ", classification = " + classification +
                ", moduleType = " + moduleType +
                ", author = " + author +
                ", version = " + version +
                ", uniqueCode = " + uniqueCode +
                ", parent = " + parent +
                ", described = " + described +
                ", isDeleted = " + isDeleted +
                ", state = " + state +
                ", isCurUseVersion = " + isCurUseVersion +
                ", modelInternalLinkBlob = " + modelInternalLinkBlob +
                ", icon = " + icon +
                ", uuid = " + uuid +
                ", sourceVersionUuid = " + sourceVersionUuid +
                ", templateId = " + templateId +
                ", side = " + side +
                ", ref = " + ref +
                ", similarityComp = " + similarityComp +
                ", similarityPerform = " + similarityPerform +
                ", similarityProc = " + similarityProc +
                ", similarityWar = " + similarityWar +
                ", similarityTotal = " + similarityTotal +
                ", image = " + image +
                ", resources2d = " + resources2d +
                ", resources3d = " + resources3d +
                "}";
    }
}
