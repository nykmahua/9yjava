package com.vire.code.scenario.module.entity.form.para;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 添加新的组件模型
 *
 * @author vire
 * @date 2021/10/9 10:39
 */
@ApiModel("新建模型")
public class ParaModuleInfoAddForm implements Serializable {

    /**
     * 模型方法名称
     */
    @ApiModelProperty("模型名称名称")
    @NotBlank(message = "模型名称不能为空")
    private String module;


    /**
     * 模型分类，用于判断当前模型所属分类
     */
    @ApiModelProperty("模型分类路径")
    @NotBlank(message = "模型分类路径")
    private String classification;

    @ApiModelProperty("模型库ID")
    @NotNull(message = "模型库ID")
    private Long  libraryId;

    public Long getLibraryId() {
        return libraryId;
    }

    public ParaModuleInfoAddForm setLibraryId(Long libraryId) {
        this.libraryId = libraryId;
        return this;
    }

    public String getModule() {
        return module;
    }

    public ParaModuleInfoAddForm setModule(String module) {
        this.module = module;
        return this;
    }

    public String getClassification() {
        return classification;
    }

    public ParaModuleInfoAddForm setClassification(String classification) {
        this.classification = classification;
        return this;
    }
}
