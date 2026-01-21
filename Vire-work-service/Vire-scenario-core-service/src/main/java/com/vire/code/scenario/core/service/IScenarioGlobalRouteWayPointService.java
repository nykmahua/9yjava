package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioGlobalRouteWayPoint;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioRouteWayPoint;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 全局路径规划航点表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 17:52:39
 */
public interface IScenarioGlobalRouteWayPointService extends IService<ScenarioGlobalRouteWayPoint> {

    /**
     * 修改路径航点表信息
     * @param routeWayPoints 航点信息
     * @param id 路径 ID
     */
    void update(List<ScenarioGlobalRouteWayPoint> routeWayPoints, Long id);

    /**
     * 删除路径航点表信息
     * @param id 路径规划 ID
     */
    void delete(Long id);

    /**
     * 查询全局路径边界点 Map
     * @return 路径边界点 Map
     */
    Map<Long, List<ScenarioGlobalRouteWayPoint>> selectMap();

}