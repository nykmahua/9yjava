package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.scenario.scenario.entity.form.ModifyCommanderChainPara;
import com.vire.code.scenario.scenario.entity.model.ChainCommand;

import java.util.List;


/**
 * <p>
 * 指挥链表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-17 15:01:36
 */
public interface IChainCommandService extends IService<ChainCommand> {


    /**
     * 修改指挥链
     * @param para
     */
    void editChainCommand(ModifyCommanderChainPara para);

    /**
     * 获取指挥链数据
     * @param scenarioEditId
     * @return
     */
    List<JsonNode> selectChainCommandByScenarioId(String scenarioEditId);
}