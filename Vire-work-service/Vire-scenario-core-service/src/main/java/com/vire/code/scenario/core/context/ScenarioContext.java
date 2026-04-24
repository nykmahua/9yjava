package com.vire.code.scenario.core.context;

import com.vire.code.base.entity.vo.ModelVO;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatform;
import lombok.Data;

import java.util.Map;

@Data
public class ScenarioContext {

    private String requestId;

    private Long scenarioId;

    private Long versionId;

    private Map<String, ScenarioPlatform> platformMap;

    public void validateScenarioInfo() {
        if (scenarioId == null || versionId == null) {
            throw new ServiceException("想定ID或版本ID为空");
        }
    }
}
