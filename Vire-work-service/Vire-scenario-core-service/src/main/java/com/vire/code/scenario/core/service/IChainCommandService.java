package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.chain.ChainCommanderEditForm;
import com.vire.code.scenario.core.entity.model.scenario.ChainCommand;
import com.vire.code.scenario.core.entity.vo.scenario.chain.ChainCommandListVO;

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
    void editChainCommand(ChainCommanderEditForm para);

    /**
     * 获取指挥链数据
     * @param scenarioId
     * @return
     */
    List<ChainCommandListVO> selectChainCommandByScenarioId(Long scenarioId);

    /**
     * 根据想定 ID 查询指挥链数据
     * @param scenarioId
     * @return
     */
    List<ChainCommand> selectListByScenarioId(Long scenarioId);
}