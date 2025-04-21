package com.vire.code.scenario.module.entity.aggregation.para;

import com.vire.code.scenario.module.entity.model.ModelSubmodelRelation;
import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.entity.model.ParaModuleParameters;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * 模型实列化基本信息
 *
 * @author vire
 * @date 2021/10/8 15:34
 */
public class ParaModuleInfoAggregation {

    private ParaModule paraModule;
    /**
     * 模型基本信息
     */
    private List<ParaModuleParameters> moduleParameters;


    private ModelSubmodelRelation modelSubmodelRelation;

    private ParaModuleParameters paraModuleParameters;

    public ModelSubmodelRelation getModelSubmodelRelation() {
        return modelSubmodelRelation;
    }

    public ParaModuleInfoAggregation setModelSubmodelRelation(ModelSubmodelRelation modelSubmodelRelation) {
        this.modelSubmodelRelation = modelSubmodelRelation;
        return this;
    }

    @ApiModelProperty("分类名字")
    private String CategoryName;

    public List<ParaModuleParameters> getModuleParameters() {
        return moduleParameters;
    }

    public void setModuleParameters(List<ParaModuleParameters> moduleParameters) {
        this.moduleParameters = moduleParameters;
    }


    public String getCategoryName() {
        return CategoryName;
    }

    public ParaModuleInfoAggregation setCategoryName(String categoryName) {
        CategoryName = categoryName;
        return this;
    }

    public ParaModule getParaModule() {
        return paraModule;
    }

    public ParaModuleInfoAggregation setParaModule(ParaModule paraModule) {
        this.paraModule = paraModule;
        return this;
    }

    public ParaModuleParameters getParaModuleParameters() {
        return paraModuleParameters;
    }

    public ParaModuleInfoAggregation setParaModuleParameters(ParaModuleParameters paraModuleParameters) {
        this.paraModuleParameters = paraModuleParameters;
        return this;
    }
}

