package com.vire.code.scenario.module.entity.form.origin;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;

/**
 * 添加原始模型参选表单
 *
 * @author vire
 * @date 2021/10/8 16:13
 */
@ApiModel("添加原始模型参选表单")
public class EquipmentModuleAddForm implements Serializable {

    /**
     * 模型方法名称
     */
    @ApiModelProperty("模型方法名称")
    private String module;

    /**
     * 模型方法自定义名称
     */
    @ApiModelProperty("模型方法自定义名称")
    private String moduleCustomName;

    /**
     * 所属包名称
     */
    @ApiModelProperty("所属包名称")
    private String packageModule;

    /**
     * 继承的模型方法名称
     */
    @ApiModelProperty("继承的模型方法名称")
    private String extendsModule;

    /**
     * 接口模型方法名称
     */
    @ApiModelProperty("接口模型方法名称")
    private String likeModule;

    /**
     * 所属文件夹
     */
    @ApiModelProperty("所属文件夹")
    private String folderName;

    /**
     * 模型文件名称
     */
    @ApiModelProperty("模型文件名称")
    private String fileName;

    /**
     * 父级
     */
    @ApiModelProperty("parent")
    private Integer parent;

    public String getModule() {
        return module;
    }

    public EquipmentModuleAddForm setModule(String module) {
        this.module = module;
        return this;
    }

    public String getModuleCustomName() {
        return moduleCustomName;
    }

    public EquipmentModuleAddForm setModuleCustomName(String moduleCustomName) {
        this.moduleCustomName = moduleCustomName;
        return this;
    }

    public String getPackageModule() {
        return packageModule;
    }

    public EquipmentModuleAddForm setPackageModule(String packageModule) {
        this.packageModule = packageModule;
        return this;
    }

    public String getExtendsModule() {
        return extendsModule;
    }

    public EquipmentModuleAddForm setExtendsModule(String extendsModule) {
        this.extendsModule = extendsModule;
        return this;
    }

    public String getLikeModule() {
        return likeModule;
    }

    public EquipmentModuleAddForm setLikeModule(String likeModule) {
        this.likeModule = likeModule;
        return this;
    }

    public String getFolderName() {
        return folderName;
    }

    public EquipmentModuleAddForm setFolderName(String folderName) {
        this.folderName = folderName;
        return this;
    }

    public String getFileName() {
        return fileName;
    }

    public EquipmentModuleAddForm setFileName(String fileName) {
        this.fileName = fileName;
        return this;
    }

    public Integer getParent() {
        return parent;
    }

    public EquipmentModuleAddForm setParent(Integer parent) {
        this.parent = parent;
        return this;
    }
}
