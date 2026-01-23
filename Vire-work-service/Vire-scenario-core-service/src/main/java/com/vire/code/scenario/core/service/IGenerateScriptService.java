package com.vire.code.scenario.core.service;

import com.vire.code.base.entity.WSFScript;

import java.io.IOException;
import java.util.List;

public interface IGenerateScriptService {

    /**
     * 生成脚本并保存至 MINIO
     * @param scenarioId 想定 ID
     */
    void generateScenarioScript(Long scenarioId) throws IOException;

    /**
     * 预览脚本
     * @param scenarioId 想定 ID
     * @return 脚本
     */
    List<WSFScript> previewScript(Long scenarioId);
}
