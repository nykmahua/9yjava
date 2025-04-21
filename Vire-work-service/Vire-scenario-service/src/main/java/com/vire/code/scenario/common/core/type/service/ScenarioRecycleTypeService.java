package com.vire.code.scenario.common.core.type.service;

import com.vire.code.base.constants.RecycleEnum;
import com.vire.code.scenario.scenario.service.IScenarioService;
import com.vire.code.base.feign.InnerUserFeign;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author luohuanran@vire.cn
 * @date 2024/10/10 11:38
 */
@Component
public class ScenarioRecycleTypeService extends AbstractScenarioRecycleTypeService {

    @Autowired
    private IScenarioService scenarioService;

    @Autowired
    private InnerUserFeign userFeign;

    public ScenarioRecycleTypeService() {
        super(RecycleEnum.SCENARIO.getCode());
    }

    @Override
    IScenarioService getScenarioService() {
        return scenarioService;
    }

    @Override
    InnerUserFeign getUserFeign() {
        return userFeign;
    }


}
