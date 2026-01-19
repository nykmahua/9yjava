package com.vire.code.scenario.scenario.service;

import com.vire.code.scenario.scenario.entity.vo.CombatResourceFlowVO;
import com.vire.code.scenario.scenario.entity.vo.CombatStatusVO;

import java.util.List;

public interface ISystemDesignService {

    /**
     * 获取作战资源流
     * @param scenarioEditId 想定编辑 ID
     * @return 作战资源
     */
    List<CombatStatusVO> combatResourceFlow(String scenarioEditId);


    /**
     * 获取作战状态图
     * @param scenarioEditId 想定编辑 ID
     * @return 作战状态
     */
    List<CombatResourceFlowVO> combatStatusMap(String scenarioEditId);
}
