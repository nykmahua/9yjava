package com.vire.code.scenario.module.entity.vo.para;

import com.vire.code.scenario.module.entity.vo.ModelSubmodelRelationVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.List;

/**
 * 模型完整信息Vo
 *
 * @author vire
 * @date 2021/10/9 14:59
 */
@ApiModel("模型完整信息Vo")
public class ParaModuleInfoAggregationVo {

    @ApiModelProperty("模型信息")
    private ParaModuleVo paraModule;
    /**
     * 模型参数信息
     */
    @ApiModelProperty("模型参数信息")
    private List<ParaModuleParametersVo> moduleParameters;

    @ApiModelProperty("分类名字和数量")
    private String CategoryName;
    @ApiModelProperty("挂载关系")
    private ModelSubmodelRelationVo modelSubmodelRelation;

    @ApiModelProperty("武器数量")
    private ParaModuleParametersVo paraModuleParameters;

    public List<ParaModuleParametersVo> getModuleParameters() {
        return moduleParameters;
    }

    public void setModuleParameters(List<ParaModuleParametersVo> moduleParameters) {
        this.moduleParameters = moduleParameters;
    }

    public ParaModuleVo getParaModule() {
        return paraModule;
    }

    public ParaModuleInfoAggregationVo setParaModule(ParaModuleVo paraModule) {
        this.paraModule = paraModule;
        return this;
    }


    public String getCategoryName() {
        return CategoryName;
    }

    public ParaModuleInfoAggregationVo setCategoryName(String categoryName) {
        CategoryName = categoryName;
        return this;
    }

    public ModelSubmodelRelationVo getModelSubmodelRelation() {
        return modelSubmodelRelation;
    }

    public ParaModuleInfoAggregationVo setModelSubmodelRelation(ModelSubmodelRelationVo modelSubmodelRelation) {
        this.modelSubmodelRelation = modelSubmodelRelation;
        return this;
    }

    public ParaModuleParametersVo getParaModuleParameters() {
        return paraModuleParameters;
    }

    public ParaModuleInfoAggregationVo setParaModuleParameters(ParaModuleParametersVo paraModuleParameters) {
        this.paraModuleParameters = paraModuleParameters;
        return this;
    }
}
