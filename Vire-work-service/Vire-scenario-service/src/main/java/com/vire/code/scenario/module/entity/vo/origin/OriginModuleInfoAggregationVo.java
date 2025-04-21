package com.vire.code.scenario.module.entity.vo.origin;

import io.swagger.annotations.ApiModel;

import java.util.List;

/**
 * 原始模型基本信息
 *
 * @author vire
 * @date 2021/10/9 9:42
 */
@ApiModel("原始模型基本信息 Vo")
public class OriginModuleInfoAggregationVo extends OriginModuleVo {

    /**
     * 模型参数信息
     */
    private List<ModuleParametersVo> parameters;

    public List<ModuleParametersVo> getParameters() {
        return parameters;
    }

    public void setParameters(List<ModuleParametersVo> parameters) {
        this.parameters = parameters;
    }
}
