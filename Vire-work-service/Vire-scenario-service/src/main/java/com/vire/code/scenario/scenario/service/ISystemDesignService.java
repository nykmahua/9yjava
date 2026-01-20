package com.vire.code.scenario.scenario.service;

import com.vire.code.scenario.module.entity.vo.CombatStatusTransitionDiagramVO;
import com.vire.code.scenario.module.entity.vo.TopOperationConceptVO;
import com.vire.code.scenario.scenario.entity.vo.CombatResourceFlowVO;
import com.vire.code.scenario.scenario.entity.vo.CombatStatusVO;

import java.util.List;

public interface ISystemDesignService {

    /**
     * 顶层作战概念图
     * @param scenarioEditId 想定编辑 ID
     * @return 顶层作战数据
     */
    List<TopOperationConceptVO> topOperationConceptMap(String scenarioEditId);

    /**
     * 作战状态转换图
     * @param scenarioEditId 想定编辑 ID
     * @return 作战状态
     */
    List<CombatStatusTransitionDiagramVO> combatStatusTransitionDiagram(String scenarioEditId);

    /**
     * 作战资源流表述图
     * @param scenarioEditId 想定编辑 ID
     * @return 作战资源六
     */
    List<CombatResourceFlowVO> combatResourceFlowDiagram(String scenarioEditId);
}
