package com.vire.code.base.feign.entity.vo;

import com.vire.code.entity.vo.BaseVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

@ApiModel("装备模型基本信息Vo")
public class OriginModuleVo extends BaseVo {

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    private Long id;

    /**
     * 模型方法名称
     */
    @ApiModelProperty("模型方法名称")
    private String module;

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
     * 所属文件夹
     */
    @ApiModelProperty("所属文件夹")
    private String folderName;

    /**
     * 模型文件名称
     */
    @ApiModelProperty("模型文件名称")
    private String fileName;



    @Override
    public Long getId() {
        return id;
    }

    @Override
    public void setId(Long id) {
        this.id = id;
    }

    public String getModule() {
        return module;
    }

    public void setModule(String module) {
        this.module = module;
    }

    public String getPackageModule() {
        return packageModule;
    }

    public void setPackageModule(String packageModule) {
        this.packageModule = packageModule;
    }

    public String getExtendsModule() {
        return extendsModule;
    }

    public void setExtendsModule(String extendsModule) {
        this.extendsModule = extendsModule;
    }

    public String getFolderName() {
        return folderName;
    }

    public void setFolderName(String folderName) {
        this.folderName = folderName;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

}
