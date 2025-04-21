package com.vire.code.base.feign.entity.vo;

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
public class ParaModuleInfoAggregationVo extends ParaModuleVo {

    /**
     * 模型参数信息
     */
    @ApiModelProperty("模型参数信息")
    private List<ParaModuleParametersVo> moduleParameters;

    /**
     * 搭载装备模型信息
     */
    private List<ParaModuleInfoAggregationVo> submodules;

    public List<ParaModuleParametersVo> getModuleParameters() {
        return moduleParameters;
    }

    public void setModuleParameters(List<ParaModuleParametersVo> moduleParameters) {
        this.moduleParameters = moduleParameters;
    }

    public List<ParaModuleInfoAggregationVo> getSubmodules() {
        return submodules;
    }

    public void setSubmodules(List<ParaModuleInfoAggregationVo> submodules) {
        this.submodules = submodules;
    }
}
