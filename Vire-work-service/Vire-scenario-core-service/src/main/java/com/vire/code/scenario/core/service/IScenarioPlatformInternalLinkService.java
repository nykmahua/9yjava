package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.internal.ScenarioPlatformInternalLinkSaveRequest;
import com.vire.code.scenario.core.entity.form.scenario.scenario.GenerateScenarioSaveRequest;
import com.vire.code.scenario.core.entity.model.ScenarioPlatformInternalLink;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatformComponent;
import com.vire.code.scenario.core.entity.vo.scenario.internal.ScenarioPlatformInternalLinkInfoVO;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 想定平台内部总线表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-03-03 18:08:33
 */
public interface IScenarioPlatformInternalLinkService extends IService<ScenarioPlatformInternalLink> {

    /**
     * 获取平台内部总线信息
     * @param platformId 平台 ID
     * @param scenarioId 想定 ID
     * @return 平台内部总线信息
     */
    List<ScenarioPlatformInternalLinkInfoVO> getInfo(Long platformId,Long scenarioId);

    /**
     * 新增平台内部总线
     * @param request 新增数据
     */
    void create(ScenarioPlatformInternalLinkSaveRequest request);

    /**
     * 删除平台内部总线
     * @param platformId 平台 ID
     * @param scenarioId 想定 ID
     */
    void delete(Long platformId,Long scenarioId);

    /**
     * 获取内部总线数据
     * @param scenarioId 想定 ID
     * @return 内部总线数据
     */
    Map<Long, Map<Long, String>> selectMapByScenarioId(Long scenarioId);

    /**
     * 保存平台内部总线数据
     * @param componentInternalLinkList 组件内部总线
     * @param platformComponentMap 平台组件 Map
     * @param platformId 平台 ID
     * @param scenarioId 想定 ID
     * @param versionId 版本 ID
     */
    void savePlatformInternalLink(List<GenerateScenarioSaveRequest.ComponentInternalLinkModel> componentInternalLinkList, Map<String, ScenarioPlatformComponent> platformComponentMap, Long platformId, Long scenarioId, Long versionId);
}
