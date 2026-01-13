package com.vire.code.scenario.core.utils.cache;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.UUID;
import com.vire.code.base.utils.LoginUtil;
import com.vire.code.scenario.core.service.IScenarioService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 想定缓存类，主要用于获取当前想定使用版本
 * @author xuek@vire.cn
 * @date 2025-12-24 12:18:38
 */
@Slf4j
@Component
public class ScenarioCache {

    private final IScenarioService scenarioService;

    /**
     * 想定本地缓存目录
     */
    private static final Path SCENARIO_CACHE_PATH_PARENT = Paths.get(FileUtil.getTmpDirPath(), "scenarioNewCache").toAbsolutePath();

    /**
     * 想定版本 MAP
     * key : 想定 ID
     * value : 版本 ID
     */
    Map<String,Long> SCENARIO_CURRENT_USE_VERSION_MAP = new ConcurrentHashMap<>();

    public ScenarioCache(IScenarioService scenarioService) {
        this.scenarioService = scenarioService;
    }

    public Long getCurrentVersionId(Long scenarioId) {
        String cacheKey = getCacheKey(scenarioId);
//        return 1L;
        // 优先从缓存获取,获取不到查询数据库
        if (SCENARIO_CURRENT_USE_VERSION_MAP.containsKey(cacheKey)) {
            return SCENARIO_CURRENT_USE_VERSION_MAP.get(cacheKey);
        }
        Long versionId = scenarioService.getUseVersion(scenarioId);
        // 重新加入缓存
        setCurrentVersionId(scenarioId,versionId);
        return versionId;

    }

    /**
     * 设备版本缓存
     * 添加想定时或发布版本时调用此方法
     *
     * @param scenarioId 想定 ID
     * @param versionId 版本 ID
     */
    public void setCurrentVersionId(Long scenarioId,Long versionId) {
        String cacheKey = getCacheKey(scenarioId);
        SCENARIO_CURRENT_USE_VERSION_MAP.put(cacheKey,versionId);
    }

    /**
     * 获取一个想定缓存目录
     */
    public static File getScenarioCacheUuidPath() {
        return SCENARIO_CACHE_PATH_PARENT.resolve(UUID.fastUUID().toString(true)).toFile();
    }

    private String getCacheKey(Long scenarioId) {
        Long userId = LoginUtil.currentUserId();
        return userId + ":" + scenarioId;
    }

    /**
     * 删除想定缓存
     */
    public static void safeCleanCache(String path) {
        try {
            if (StringUtils.isEmpty(path)) {
                return;
            }
            FileUtil.del(FileUtil.getParent(path, 1));
            log.info("删除想定缓存：{}", path);
        } catch (Exception e) {
            log.error("删除想定缓存失败,路径:{}：{}", path, e.getMessage());
        }
    }
}
