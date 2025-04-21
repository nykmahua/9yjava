package com.vire.code.scenario.module.entity.form.para;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 添加新的组件模型
 *
 * @author vire
 * @date 2021/10/9 10:39
 */
@Data
@ApiModel("模型表单")
public class ParaModuleForm implements Serializable {
    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private String createdTime;

    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    private String updatedTime;

    /**
     * 创建人员
     */
    @ApiModelProperty("创建人员")
    private String createdBy;

    /**
     * 更新人员
     */
    @ApiModelProperty("更新人员")
    private String updatedBy;

    @NotNull(message = "id不能为空")
    @ApiModelProperty(value = "主键id")
    private Long id;

    @ApiModelProperty("模板名称")
    private String module;

    private String moduleCustomName;

    @ApiModelProperty("实例组件或模版组件")
    private String packageModule;

    private String extendsModule;

    @ApiModelProperty("类型")
    private String type;


    private String parentModel;

    @ApiModelProperty("父类路径")
    private String classification;

    @ApiModelProperty(value = "作战域")
    private String classificationCategory;
    @ApiModelProperty(value = "模型类型")
    private String classificationType;
    @ApiModelProperty(value = "模型种类")
    private String classificationKind;

    private String moduleType;

    private String author;

    @ApiModelProperty("版本")
    private String version;

    private Integer uniqueCode;

    private Integer parent;

    @ApiModelProperty("描述")
    private String described;

    private Byte isDeleted;

    @ApiModelProperty("国别")
    private String state;

    @ApiModelProperty("是否是当前版本")
    private Byte isCurUseVersion;

    private String modelInternalLinkBlob;

    private String icon;

    private String uuid;

    private String sourceVersionUuid;
    @ApiModelProperty("原始模版id")
    private Long templateId;

    @ApiModelProperty("阵营")
    private String side;

    private String ref;

    /**
     * 模型可信度是一位小数
     */
    @ApiModelProperty("组成相似性")
    private String similarityComp;
    @ApiModelProperty("性能相似性")
    private String similarityPerform;
    @ApiModelProperty("过程相似性")
    private String similarityProc;
    @ApiModelProperty("作战使用相似性")
    private String similarityWar;
    @ApiModelProperty("总可信度")
    private String similarityTotal;

    @ApiModelProperty(value = "图片资源ID")
    private String image;
    @ApiModelProperty(value = "三维模型资源ID")
    private String resources3d;

    private String resources2d;

    @ApiModelProperty(value = "模型库ID")
    private Long libraryId;

    @ApiModelProperty(value = "军标")
    private String symbol;

    // 转为resource3d
    // 平台模型基本信息保存时，
    // null：表示未变更三维模型
    private Long resources3dId;
    // 转为image
    private Long imageId;

    public Long getResources3dId() {
        return resources3dId;
    }

    public ParaModuleForm setResources3dId(Long resources3dId) {
        this.resources3dId = resources3dId;
        return this;
    }

    public Long getImageId() {
        return imageId;
    }

    public ParaModuleForm setImageId(Long imageId) {
        this.imageId = imageId;
        return this;
    }

    public String getSymbol() {
        return symbol;
    }

    public ParaModuleForm setSymbol(String symbol) {
        this.symbol = symbol;
        return this;
    }

    public Long getLibraryId() {
        return libraryId;
    }

    public ParaModuleForm setLibraryId(Long libraryId) {
        this.libraryId = libraryId;
        return this;
    }

    public Long getId() {
        return id;
    }

    public ParaModuleForm setId(Long id) {
        this.id = id;
        return this;
    }

    public String getModule() {
        return module;
    }

    public ParaModuleForm setModule(String module) {
        this.module = module;
        return this;
    }

    public String getModuleCustomName() {
        return moduleCustomName;
    }

    public ParaModuleForm setModuleCustomName(String moduleCustomName) {
        this.moduleCustomName = moduleCustomName;
        return this;
    }

    public String getPackageModule() {
        return packageModule;
    }

    public ParaModuleForm setPackageModule(String packageModule) {
        this.packageModule = packageModule;
        return this;
    }

    public String getExtendsModule() {
        return extendsModule;
    }

    public ParaModuleForm setExtendsModule(String extendsModule) {
        this.extendsModule = extendsModule;
        return this;
    }

    public String getType() {
        return type;
    }

    public ParaModuleForm setType(String type) {
        this.type = type;
        return this;
    }

    public String getParentModel() {
        return parentModel;
    }

    public ParaModuleForm setParentModel(String parentModel) {
        this.parentModel = parentModel;
        return this;
    }

    public String getClassification() {
        return classification;
    }

    public ParaModuleForm setClassification(String classification) {
        this.classification = classification;
        return this;
    }

    public String getModuleType() {
        return moduleType;
    }

    public ParaModuleForm setModuleType(String moduleType) {
        this.moduleType = moduleType;
        return this;
    }

    public String getAuthor() {
        return author;
    }

    public ParaModuleForm setAuthor(String author) {
        this.author = author;
        return this;
    }

    public String getVersion() {
        return version;
    }

    public ParaModuleForm setVersion(String version) {
        this.version = version;
        return this;
    }

    public Integer getUniqueCode() {
        return uniqueCode;
    }

    public ParaModuleForm setUniqueCode(Integer uniqueCode) {
        this.uniqueCode = uniqueCode;
        return this;
    }

    public Integer getParent() {
        return parent;
    }

    public ParaModuleForm setParent(Integer parent) {
        this.parent = parent;
        return this;
    }

    public String getDescribed() {
        return described;
    }

    public ParaModuleForm setDescribed(String described) {
        this.described = described;
        return this;
    }

    public Byte getIsDeleted() {
        return isDeleted;
    }

    public ParaModuleForm setIsDeleted(Byte isDeleted) {
        this.isDeleted = isDeleted;
        return this;
    }

    public String getState() {
        return state;
    }

    public ParaModuleForm setState(String state) {
        this.state = state;
        return this;
    }

    public Byte getIsCurUseVersion() {
        return isCurUseVersion;
    }

    public ParaModuleForm setIsCurUseVersion(Byte isCurUseVersion) {
        this.isCurUseVersion = isCurUseVersion;
        return this;
    }

    public String getModelInternalLinkBlob() {
        return modelInternalLinkBlob;
    }

    public ParaModuleForm setModelInternalLinkBlob(String modelInternalLinkBlob) {
        this.modelInternalLinkBlob = modelInternalLinkBlob;
        return this;
    }

    public String getIcon() {
        return icon;
    }

    public ParaModuleForm setIcon(String icon) {
        this.icon = icon;
        return this;
    }

    public String getUuid() {
        return uuid;
    }

    public ParaModuleForm setUuid(String uuid) {
        this.uuid = uuid;
        return this;
    }

    public String getSourceVersionUuid() {
        return sourceVersionUuid;
    }

    public ParaModuleForm setSourceVersionUuid(String sourceVersionUuid) {
        this.sourceVersionUuid = sourceVersionUuid;
        return this;
    }

    public Long getTemplateId() {
        return templateId;
    }

    public ParaModuleForm setTemplateId(Long templateId) {
        this.templateId = templateId;
        return this;
    }

    public String getSide() {
        return side;
    }

    public ParaModuleForm setSide(String side) {
        this.side = side;
        return this;
    }

    public String getRef() {
        return ref;
    }

    public ParaModuleForm setRef(String ref) {
        this.ref = ref;
        return this;
    }

    public String getSimilarityComp() {
        return similarityComp;
    }

    public ParaModuleForm setSimilarityComp(String similarityComp) {
        this.similarityComp = similarityComp;
        return this;
    }

    public String getSimilarityPerform() {
        return similarityPerform;
    }

    public ParaModuleForm setSimilarityPerform(String similarityPerform) {
        this.similarityPerform = similarityPerform;
        return this;
    }

    public String getSimilarityProc() {
        return similarityProc;
    }

    public ParaModuleForm setSimilarityProc(String similarityProc) {
        this.similarityProc = similarityProc;
        return this;
    }

    public String getSimilarityWar() {
        return similarityWar;
    }

    public ParaModuleForm setSimilarityWar(String similarityWar) {
        this.similarityWar = similarityWar;
        return this;
    }

    public String getSimilarityTotal() {
        return similarityTotal;
    }

    public ParaModuleForm setSimilarityTotal(String similarityTotal) {
        this.similarityTotal = similarityTotal;
        return this;
    }

    public String getImage() {
        return image;
    }

    public ParaModuleForm setImage(String image) {
        this.image = image;
        return this;
    }

    public String getResources2d() {
        return resources2d;
    }

    public ParaModuleForm setResources2d(String resources2d) {
        this.resources2d = resources2d;
        return this;
    }

    public String getResources3d() {
        return resources3d;
    }

    public ParaModuleForm setResources3d(String resources3d) {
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

    public String getCreatedTime() {
        return createdTime;
    }

    public ParaModuleForm setCreatedTime(String createdTime) {
        this.createdTime = createdTime;
        return this;
    }

    public String getUpdatedTime() {
        return updatedTime;
    }

    public ParaModuleForm setUpdatedTime(String updatedTime) {
        this.updatedTime = updatedTime;
        return this;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public ParaModuleForm setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
        return this;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public ParaModuleForm setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
        return this;
    }
}
