package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.scenario.GenerateScenarioSaveRequest;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioRouteWayPoint;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 路径规划航点表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-23 14:27:17
 */
public interface IScenarioRouteWayPointService extends IService<ScenarioRouteWayPoint> {


    /**
     * 根据路径 ID 和 想定 ID 删除航点数据
     * @param routePlanId 路径 ID
     * @param scenarioId 想定 ID
     */
    void removeByRouteIdAndScenarioId(Long routePlanId, Long scenarioId);

    /**
     * 根据想定ID 查询航点数据
     * @param scenarioId 想定 ID
     * @return 航点 map
     */
    Map<Long, List<ScenarioRouteWayPoint>> selectMapByScenarioId(Long scenarioId);

    /**
     * 根据想定 ID 和 路径规划 ID 查询航点数据
     * @param scenarioId 想定 ID
     * @param routePlanId 路径规划 ID
     * @return 航点
     */
    List<ScenarioRouteWayPoint> selectListByScenarioIdAndRoutePlanId(Long scenarioId, Long routePlanId);

    /**
     * copy
     * @param scenarioId 想定 ID
     * @param newScenarioId 新想定 ID
     * @param versionId 版本 ID
     * @param routePlanId 路径规划 ID
     * @param newRoutePlanId 新路径规划 ID
     */
    void copy(Long scenarioId, Long newScenarioId, Long versionId, Long routePlanId, Long newRoutePlanId);

    /**
     * 修改平台初始坐标
     * @param scenarioId 想定 ID
     * @param routePlanId 路径规划 ID
     * @param longitude 经度
     * @param latitude 纬度
     */
    void updatePlatformInitialCoordinate(Long scenarioId, Long routePlanId, BigDecimal longitude, BigDecimal latitude);

    /**
     * 保存航路点
     * @param waypointList 航路点信息
     * @param routePlanId 路径规划 ID
     * @param scenarioId 想定 ID
     * @param versionId 版本 ID
     */
    void savePlatformWayPoint(List<GenerateScenarioSaveRequest.WaypointModel> waypointList, Long routePlanId, Long scenarioId, Long versionId);
}
