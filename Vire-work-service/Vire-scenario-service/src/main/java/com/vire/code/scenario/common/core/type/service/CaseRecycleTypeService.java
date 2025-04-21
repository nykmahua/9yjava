package com.vire.code.scenario.common.core.type.service;

import com.vire.code.base.constants.RecycleEnum;
import com.vire.code.base.feign.InnerUserFeign;
import com.vire.code.scenario.scenario.service.IScenarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author luohuanran@vire.cn
 * @date 2024/10/10 11:51
 */
@Component
public class CaseRecycleTypeService extends AbstractScenarioRecycleTypeService {

    @Autowired
    private IScenarioService scenarioService;

    @Autowired
    private InnerUserFeign userFeign;

    public CaseRecycleTypeService() {
        super(RecycleEnum.CASE.getCode());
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
