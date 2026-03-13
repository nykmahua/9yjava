package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.environment.ScenarioEnvironmentEditForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.GenerateScenarioSaveRequest;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioEnvironmental;
import com.vire.code.scenario.core.entity.vo.scenario.environment.ScenarioEnvironmentInfoVO;

/**
 * <p>
 * 想定环境模型表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-16 15:55:54
 */
public interface IScenarioEnvironmentalService extends IService<ScenarioEnvironmental> {


    /**
     * 保存环境配置参数
     * @param req 请求参数
     */
    void saveEnvironment(ScenarioEnvironmentEditForm req);

    /**
     * 获取环境数据
     * @param scenarioId 想定ID
     * @return
     */
    ScenarioEnvironmentInfoVO getEnvironmental(Long scenarioId);

    /**
     * 获取环境数据
     * @param scenarioId 想定ID
     * @return
     */
    ScenarioEnvironmental getByScenarioId(Long scenarioId);

    /**
     * copy
     * @param scenarioId 想定 ID
     * @param newScenarioId 新想定 ID
     * @param versionId 版本 ID
     */
    void copy(Long scenarioId, Long newScenarioId, Long versionId);

    /**
     * 保存环境信息
     * @param environment 环境数据
     * @param scenarioId 想定 ID
     * @param versionId 版本 ID
     */
    void saveEnvironment(GenerateScenarioSaveRequest.EnvironmentModel environment, Long scenarioId, Long versionId);
}
