package com.vire.code.scenario.module.entity.aggregation.origin;

import com.vire.code.scenario.module.entity.model.ModuleParameters;
import com.vire.code.scenario.module.entity.model.OriginModule;

import java.util.List;

/**
 * 模型聚合基本信息
 *
 * @author vire
 * @date 2021/10/9 9:36
 */
public class OriginModuleInfoAggregation extends OriginModule {

    /**
     * 模型参数信息
     */
    private List<ModuleParameters> parameters;

    public List<ModuleParameters> getParameters() {
        return parameters;
    }

    public void setParameters(List<ModuleParameters> parameters) {
        this.parameters = parameters;
    }
}
