package com.vire.code.scenario.scenario.entity.vo;

import java.util.List;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import com.vire.code.entity.vo.BaseQueryVo;

/**
 * <p>
 *  VO 实体类
 * </p>
 *
 * @author vire
 * @since 2024-05-14 21:24:18
 */
@ApiModel(value = "ModuleVo", description = "")
public class ModuleVo extends BaseQueryVo {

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

    /**
     * 子模型
     */
    @ApiModelProperty("子模型")
    private List<ModuleVo> subModuleList;

    /**
     * 模型参数
     */
    @ApiModelProperty("模型参数")
    private List<ModuleParametersVo> moduleParametersVoList;

    public List<ModuleParametersVo> getModuleParametersVoList() {
        return moduleParametersVoList;
    }

    public void setModuleParametersVoList(List<ModuleParametersVo> moduleParametersVoList) {
        this.moduleParametersVoList = moduleParametersVoList;
    }

    public List<ModuleVo> getSubModuleList() {
        return subModuleList;
    }

    public void setSubModuleList(List<ModuleVo> subModuleList) {
        this.subModuleList = subModuleList;
    }

    public Long getId() {
        return id;
    }

    public ModuleVo setId(Long id) {
        this.id = id;
        return this;
    }

    public String getModule() {
        return module;
    }

    public ModuleVo setModule(String module) {
        this.module = module;
        return this;
    }

    public String getModuleCustomName() {
        return moduleCustomName;
    }

    public ModuleVo setModuleCustomName(String moduleCustomName) {
        this.moduleCustomName = moduleCustomName;
        return this;
    }

    public String getPackageModule() {
        return packageModule;
    }

    public ModuleVo setPackageModule(String packageModule) {
        this.packageModule = packageModule;
        return this;
    }

    public String getExtendsModule() {
        return extendsModule;
    }

    public ModuleVo setExtendsModule(String extendsModule) {
        this.extendsModule = extendsModule;
        return this;
    }

    public String getType() {
        return type;
    }

    public ModuleVo setType(String type) {
        this.type = type;
        return this;
    }

    public String getParentModel() {
        return parentModel;
    }

    public ModuleVo setParentModel(String parentModel) {
        this.parentModel = parentModel;
        return this;
    }

    public String getClassification() {
        return classification;
    }

    public ModuleVo setClassification(String classification) {
        this.classification = classification;
        return this;
    }

    public String getModuleType() {
        return moduleType;
    }

    public ModuleVo setModuleType(String moduleType) {
        this.moduleType = moduleType;
        return this;
    }

    public String getAuthor() {
        return author;
    }

    public ModuleVo setAuthor(String author) {
        this.author = author;
        return this;
    }

    public String getVersion() {
        return version;
    }

    public ModuleVo setVersion(String version) {
        this.version = version;
        return this;
    }

    public Integer getUniqueCode() {
        return uniqueCode;
    }

    public ModuleVo setUniqueCode(Integer uniqueCode) {
        this.uniqueCode = uniqueCode;
        return this;
    }

    public Integer getParent() {
        return parent;
    }

    public ModuleVo setParent(Integer parent) {
        this.parent = parent;
        return this;
    }

    public String getDescribed() {
        return described;
    }

    public ModuleVo setDescribed(String described) {
        this.described = described;
        return this;
    }

    public String getState() {
        return state;
    }

    public ModuleVo setState(String state) {
        this.state = state;
        return this;
    }

    public Integer getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(Integer isDeleted) {
        this.isDeleted = isDeleted;
    }

    public Integer getIsCurUseVersion() {
        return isCurUseVersion;
    }

    public void setIsCurUseVersion(Integer isCurUseVersion) {
        this.isCurUseVersion = isCurUseVersion;
    }

    public String getResources2d() {
        return resources2d;
    }

    public void setResources2d(String resources2d) {
        this.resources2d = resources2d;
    }

    public String getResources3d() {
        return resources3d;
    }

    public void setResources3d(String resources3d) {
        this.resources3d = resources3d;
    }

    public String getModelInternalLinkBlob() {
        return modelInternalLinkBlob;
    }

    public void setModelInternalLinkBlob(String modelInternalLinkBlob) {
        this.modelInternalLinkBlob = modelInternalLinkBlob;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getUuid() {
        return uuid;
    }

    public ModuleVo setUuid(String uuid) {
        this.uuid = uuid;
        return this;
    }

    public String getSourceVersionUuid() {
        return sourceVersionUuid;
    }

    public ModuleVo setSourceVersionUuid(String sourceVersionUuid) {
        this.sourceVersionUuid = sourceVersionUuid;
        return this;
    }

    public Long getTemplateId() {
        return templateId;
    }

    public ModuleVo setTemplateId(Long templateId) {
        this.templateId = templateId;
        return this;
    }

    public String getSide() {
        return side;
    }

    public ModuleVo setSide(String side) {
        this.side = side;
        return this;
    }

    public String getRef() {
        return ref;
    }

    public ModuleVo setRef(String ref) {
        this.ref = ref;
        return this;
    }

    public String getSimilarityComp() {
        return similarityComp;
    }

    public ModuleVo setSimilarityComp(String similarityComp) {
        this.similarityComp = similarityComp;
        return this;
    }

    public String getSimilarityPerform() {
        return similarityPerform;
    }

    public ModuleVo setSimilarityPerform(String similarityPerform) {
        this.similarityPerform = similarityPerform;
        return this;
    }

    public String getSimilarityProc() {
        return similarityProc;
    }

    public ModuleVo setSimilarityProc(String similarityProc) {
        this.similarityProc = similarityProc;
        return this;
    }

    public String getSimilarityWar() {
        return similarityWar;
    }

    public ModuleVo setSimilarityWar(String similarityWar) {
        this.similarityWar = similarityWar;
        return this;
    }

    public String getSimilarityTotal() {
        return similarityTotal;
    }

    public ModuleVo setSimilarityTotal(String similarityTotal) {
        this.similarityTotal = similarityTotal;
        return this;
    }

    public String getImage() {
        return image;
    }

    public ModuleVo setImage(String image) {
        this.image = image;
        return this;
    }

    @Override
    public String toString() {
        return "Module{" +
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
        "}";
    }
}
