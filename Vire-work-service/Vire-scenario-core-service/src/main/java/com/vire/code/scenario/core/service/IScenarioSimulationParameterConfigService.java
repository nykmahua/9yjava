package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.vire.code.scenario.core.entity.form.scenario.scenario.GenerateScenarioSaveRequest;
import com.vire.code.scenario.core.entity.form.scenario.scenario.SimulationEventItemAddForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.SimulationGeneralAddForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioSimulationParameterConfig;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.config.ScenarioSimulationParameterConfigInfoVO;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.config.SimulationEventSettingVO;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.config.SimulationEventVO;
import com.vire.code.scenario.core.entity.vo.scenario.scenario.config.SimulationGeneralSettingVO;

import java.util.List;

/**
 * <p>
 * 想定仿真参数配置表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-29 12:03:25
 */
public interface IScenarioSimulationParameterConfigService extends IService<ScenarioSimulationParameterConfig> {

    /**
     * 获取想定仿真参数配置详情
     * @param scenarioId 想定 ID
     * @return
     */
    ScenarioSimulationParameterConfigInfoVO getSimulationParameterConfigInfo(Long scenarioId);

    /**
     * 获取事件输出设置
     * @param scenarioId 想定ID
     * @return 事件输出设置详情
     */
    List<SimulationEventSettingVO> getEventSetting(Long scenarioId) throws JsonProcessingException;

    /**
     * 获取事件集合
     * @param scenarioId 想定ID
     * @return 事件集合
     */
    SimulationEventVO getEventList(Long scenarioId) throws JsonProcessingException;

    /**
     * 更改配置参数
     * @param simulationEventItemAddForm 保存参数
     */
    void save(SimulationEventItemAddForm simulationEventItemAddForm);

    /**
     * 根据想定 ID 查询事件数据
     * @param scenarioId 想定 ID
     * @return 事件数据
     */
    ScenarioSimulationParameterConfig getByScenarioId(Long scenarioId);

    /**
     * copy
     * @param scenarioId 想定 ID
     * @param newScenarioId 新想定 ID
     * @param versionId 版本 ID
     */
    void copy(Long scenarioId, Long newScenarioId, Long versionId);

    /**
     * 获取通用参数
     * @param scenarioId 想定参数
     * @return 通用参数
     */
    SimulationGeneralSettingVO getGeneralSetting(Long scenarioId);

    /**
     * 更新通用参数
     * @param simulationGeneralAddForm 通用参数
     */
    void updateGeneralSetting(SimulationGeneralAddForm simulationGeneralAddForm);

    /**
     * 保存事件
     * @param eventModel 事件
     * @param scenarioId 想定 ID
     * @param versionId 版本 ID
     */
    void saveSimulationConfig(GenerateScenarioSaveRequest.EventModel eventModel, Long scenarioId, Long versionId);
}
