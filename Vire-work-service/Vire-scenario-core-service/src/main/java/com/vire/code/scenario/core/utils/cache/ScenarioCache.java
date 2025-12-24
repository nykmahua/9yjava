package com.vire.code.scenario.core.utils.cache;

import com.vire.code.scenario.core.service.IScenarioService;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 想定缓存类，主要用于获取当前想定使用版本
 * @author xuek@vire.cn
 * @date 2025-12-24 12:18:38
 */
@Component
public class ScenarioCache {

    private final IScenarioService scenarioService;

    /**
     * 想定版本 MAP
     * key : 想定 ID
     * value : 版本 ID
     */
    Map<Long,Long> SCENARIO_CURRENT_USE_VERSION_MAP = new ConcurrentHashMap<>();

    public ScenarioCache(IScenarioService scenarioService) {
        this.scenarioService = scenarioService;
    }

    public Long getCurrentVersionId(Long scenarioId) {
        return 1L;
//        // 优先从缓存获取,获取不到查询数据库
//        if (SCENARIO_CURRENT_USE_VERSION_MAP.containsKey(scenarioId)) {
//            return SCENARIO_CURRENT_USE_VERSION_MAP.get(scenarioId);
//        }
//        Long versionId = scenarioService.getUseVersion(scenarioId);
//        // 重新加入缓存
//        setCurrentVersionId(scenarioId,versionId);
//        return versionId;

    }


    /**
     * 设备版本缓存
     * 添加想定时或发布版本时调用此方法
     *
     * @param scenarioId 想定 ID
     * @param versionId 版本 ID
     */
    public void setCurrentVersionId(Long scenarioId,Long versionId) {
        SCENARIO_CURRENT_USE_VERSION_MAP.put(scenarioId,versionId);
    }
}
