package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioAreaBoundaryPoint;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioGlobalAreaBoundaryPoint;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 全局区域边界点表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 17:52:39
 */
public interface IScenarioGlobalAreaBoundaryPointService extends IService<ScenarioGlobalAreaBoundaryPoint> {

    /**
     * 修改边界点数据
     * @param points 边界点
     * @param globalAreaPlanId 全局区域规划 ID
     */
    void update(List<ScenarioGlobalAreaBoundaryPoint> points, Long globalAreaPlanId);

    /**
     * 删除边界点数据
     * @param globalAreaPlanId 全局区域规划 ID
     */
    void delete(Long globalAreaPlanId);

    /**
     * 查询边界点数据
     * @return 区域边界点数据
     */
    Map<Long, List<ScenarioGlobalAreaBoundaryPoint>> selectMap();

}