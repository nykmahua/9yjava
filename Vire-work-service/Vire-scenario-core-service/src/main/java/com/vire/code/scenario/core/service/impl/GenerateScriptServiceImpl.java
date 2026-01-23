package com.vire.code.scenario.core.service.impl;

import com.vire.code.base.entity.WSFScript;
import com.vire.code.scenario.core.service.IGenerateScriptService;
import com.vire.code.scenario.core.utils.scripts.GenerateScriptUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.util.List;

@Service
public class GenerateScriptServiceImpl implements IGenerateScriptService {

    @Resource
    private GenerateScriptUtils generateScriptUtils;

    @Override
    public void generateScenarioScript(Long scenarioId) throws IOException {
        generateScriptUtils.generateScenarioScript(scenarioId);
    }

    @Override
    public List<WSFScript> previewScript(Long scenarioId) {
        return generateScriptUtils.previewScript(scenarioId);
    }
}
