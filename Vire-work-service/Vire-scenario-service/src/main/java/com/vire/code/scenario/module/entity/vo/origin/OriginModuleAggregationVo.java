package com.vire.code.scenario.module.entity.vo.origin;

import io.swagger.annotations.ApiModel;

import java.io.Serializable;
import java.util.List;

/**
 * 原始模型聚合
 *
 * @author vire
 * @date 2021/10/8 16:13
 */
@ApiModel("原始模型聚合 Vo")
public class OriginModuleAggregationVo extends OriginModuleVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 参数信息
     */
    private ModuleParametersVo moduleParameters;

    private List<OriginModuleAggregationVo> childNode;


    public ModuleParametersVo getModuleParameters() {
        return moduleParameters;
    }

    public void setModuleParameters(ModuleParametersVo moduleParameters) {
        this.moduleParameters = moduleParameters;
    }

    public List<OriginModuleAggregationVo> getChildNode() {
        return childNode;
    }

    public void setChildNode(List<OriginModuleAggregationVo> childNode) {
        this.childNode = childNode;
    }
}
