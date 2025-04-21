package com.vire.code.scenario.scenario.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.scenario.scenario.entity.form.ModifyCommanderChainPara;

import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/1 17:38
 */
public interface ICommanderChainService {
    /**
     * 通过想定id查询指挥链
     */
    List<JsonNode> getCommanderChainByScenarioId(String scenarioEditId);

    /**
     * 修改指挥链
     */
    void modifyCommanderChain(ModifyCommanderChainPara para);
}
