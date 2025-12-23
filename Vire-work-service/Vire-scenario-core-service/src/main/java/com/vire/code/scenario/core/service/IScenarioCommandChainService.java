package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.chain.ScenarioCommandChainEditForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioCommandChain;
import com.vire.code.scenario.core.entity.vo.scenario.chain.ScenarioCommandChainListVO;

import java.util.List;


/**
 * <p>
 * 指挥链表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-17 15:01:36
 */
public interface IScenarioCommandChainService extends IService<ScenarioCommandChain> {


    /**
     * 修改指挥链
     * @param para
     */
    void editChainCommand(ScenarioCommandChainEditForm para);

    /**
     * 获取指挥链数据
     * @param scenarioId
     * @return
     */
    List<ScenarioCommandChainListVO> selectChainCommandByScenarioId(Long scenarioId);

    /**
     * 根据想定 ID 查询指挥链数据
     * @param scenarioId
     * @return
     */
    List<ScenarioCommandChain> selectListByScenarioId(Long scenarioId);
}