package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.model.scenario.ChainCommandPlatform;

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
public interface IChainCommandPlatformService extends IService<ChainCommandPlatform> {


    /**
     * 查询指挥链下的分配平台
     * @param scenarioId 想定ID
     * @return
     */
    Map<Long, List<ChainCommandPlatform>> selectChainCommandPlatformMapByScenarioId(Long scenarioId);

    /**
     * 保存分配信息
     * @param platformId 平台名称
     * @param chainId 指挥链 ID
     * @param scenarioId 想定 ID
     */
    void saveChainPlatform(Long platformId, Long chainId, Long scenarioId);

    /**
     * 删除分配信息
     * @param platformId 平台名称
     * @param chainId 指挥链 ID
     * @param scenarioId 想定 ID
     */
    void deleteChainPlatform(Long platformId, Long chainId, Long scenarioId);

    /**
     * 根据想定
     * @param scenarioId
     * @return
     */
    List<ChainCommandPlatform> selectListByScenarioId(Long scenarioId);
}