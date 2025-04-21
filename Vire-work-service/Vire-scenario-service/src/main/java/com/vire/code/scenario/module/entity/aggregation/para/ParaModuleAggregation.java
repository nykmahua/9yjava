package com.vire.code.scenario.module.entity.aggregation.para;

import com.vire.code.scenario.module.entity.model.ParaModule;
import com.vire.code.scenario.module.entity.model.ParaModuleParameters;

/**
 * 模型实列化基本信息
 *
 * @author vire
 * @date 2021/10/8 15:34
 */
public class ParaModuleAggregation extends ParaModule {

    /**
     * 模型基本信息
     */
    private ParaModuleParameters moduleParameters;

    public ParaModuleParameters getModuleParameters() {
        return moduleParameters;
    }

    public void setModuleParameters(ParaModuleParameters moduleParameters) {
        this.moduleParameters = moduleParameters;
    }
}

