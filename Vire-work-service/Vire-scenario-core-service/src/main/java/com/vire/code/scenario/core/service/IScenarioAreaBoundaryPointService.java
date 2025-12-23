package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioAreaBoundaryPoint;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 区域边界点表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-16 15:22:05
 */
public interface IScenarioAreaBoundaryPointService extends IService<ScenarioAreaBoundaryPoint> {

    /**
     * 根据想定 ID 查询区域边界点数据
     * @param scenarioId
     * @return
     */
    Map<Long, List<ScenarioAreaBoundaryPoint>> selectMapByScenarioId(Long scenarioId);
}