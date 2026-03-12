package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.scenario.GenerateScenarioSaveRequest;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioCommandChainPlatform;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatform;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 指挥链平台表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-17 16:04:49
 */
public interface IScenarioCommandChainPlatformService extends IService<ScenarioCommandChainPlatform> {


    /**
     * 查询指挥链下的分配平台
     * @param scenarioId 想定ID
     * @return 指挥链 map    key: 指挥链 ID ； value：指挥链中的平台
     */
    Map<Long, List<ScenarioCommandChainPlatform>> selectMapByScenarioId(Long scenarioId);

    /**
     * 保存分配信息
     * @param commander 指挥官 ID
     * @param platformId 平台 ID
     * @param commandChainId 指挥链 ID
     * @param scenarioId 想定 ID
     * @param version 版本 ID
     */
    void saveChainPlatform(Long commander,Long platformId, Long commandChainId, Long scenarioId,Long version);

    /**
     * 删除分配信息
     * @param platformId 平台名称
     * @param commandChainId 指挥链 ID
     * @param scenarioId 想定 ID
     */
    void deleteChainPlatform(Long platformId, Long commandChainId, Long scenarioId);

    /**
     * 根据想定
     * @param scenarioId 想定 ID
     * @return 指挥链列表
     */
    List<ScenarioCommandChainPlatform> selectListByScenarioId(Long scenarioId);

    /**
     * 删除分配信息
     * @param commandChainId 指挥链ID
     * @param scenarioId 想定ID
     */
    void deleteByCommandChainIdAndScenarioId(Long commandChainId,Long scenarioId);

    /**
     * copy
     * @param scenarioId 想定 ID
     * @param newScenarioId 新想定 ID
     * @param versionId 版本 ID
     * @param commandChainId 指挥链 ID
     * @param newCommandChainId 新指挥链 ID
     */
    void copy(Long scenarioId, Long newScenarioId, Long versionId, Long commandChainId, Long newCommandChainId);

    /**
     * 删除平台在其他指挥链的信息
     * @param platformIdList 平台 ID
     * @param commandChainId 指挥链 ID
     * @param scenarioId 想定 ID
     */
    void deleteOtherCommandChain(List<Long> platformIdList, Long commandChainId,Long scenarioId);

    /**
     * 保存指挥链信息
     * @param commandChainPlatformModel 指挥链平台信息
     * @param commandChainId 指挥链 ID
     * @param scenarioId 想定 ID
     * @param versionId 版本 ID
     */
    void saveCommandChainPlatform(GenerateScenarioSaveRequest.CommandChainPlatformModel commandChainPlatformModel, Map<String, ScenarioPlatform> platformMap, Long commandChainId, Long scenarioId, Long versionId);
}
