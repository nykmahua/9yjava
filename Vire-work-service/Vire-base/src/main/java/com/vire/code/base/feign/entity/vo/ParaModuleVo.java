package com.vire.code.base.feign.entity.vo;

import com.vire.code.entity.vo.BaseVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 参数装备Vo
 *
 * @author vire
 * @date 2021/10/9 11:00
 */
@ApiModel("参数装备Vo")
public class ParaModuleVo extends BaseVo {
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
     *
     */
    @ApiModelProperty("模型分类，用于判断当前模型所属分类")
    private String classification;

    /**
     * 作者
     */
    @ApiModelProperty("作者")
    private String author;

    /**
     * 版本
     */
    @ApiModelProperty("版本")
    private String version;

    /**
     * 描述信息
     */
    @ApiModelProperty("描述信息")
    private String described;

    /**
     * 模型分类
     */
    @ApiModelProperty("模型分类")
    private String moduleType;

    /**
     * 唯一编码
     */
    @ApiModelProperty("唯一编码")
    private Integer uniqueCode;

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

    public String getClassification() {
        return classification;
    }

    public void setClassification(String classification) {
        this.classification = classification;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getDescribed() {
        return described;
    }

    public void setDescribed(String described) {
        this.described = described;
    }

    public String getModuleType() {
        return moduleType;
    }

    public void setModuleType(String moduleType) {
        this.moduleType = moduleType;
    }

    public Integer getUniqueCode() {
        return uniqueCode;
    }

    public ParaModuleVo setUniqueCode(Integer uniqueCode) {
        this.uniqueCode = uniqueCode;
        return this;
    }
}
