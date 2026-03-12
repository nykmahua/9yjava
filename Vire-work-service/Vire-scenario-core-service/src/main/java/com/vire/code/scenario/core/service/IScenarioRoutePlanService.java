package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.route.ScenarioRouteAddForm;
import com.vire.code.scenario.core.entity.form.scenario.route.ScenarioRouteDeleteForm;
import com.vire.code.scenario.core.entity.form.scenario.route.ScenarioRouteEditForm;
import com.vire.code.scenario.core.entity.form.scenario.route.TrackAddForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.GenerateScenarioSaveRequest;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioRoutePlan;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioRouteWayPoint;
import com.vire.code.scenario.core.entity.vo.scenario.route.RouteWayPointVO;
import com.vire.code.scenario.core.entity.vo.scenario.route.ScenarioRoutePlanVO;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;


/**
 * <p>
 * 路径规划表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-16 14:18:49
 */
public interface IScenarioRoutePlanService extends IService<ScenarioRoutePlan> {


    /**
     * 保存路径规划
     * @param routeAddForm
     */
    void saveRoutePlan(ScenarioRouteAddForm routeAddForm);

    /**
     * 编辑路径规划
     * @param editForm
     */
    void editRoutePlan(ScenarioRouteEditForm editForm);

    /**
     * 查询想定路径规划数据
     * @param scenarioId 想定编辑 ID
     * @return
     */
    List<ScenarioRoutePlanVO> selectRoutePlanVOList(Long scenarioId);

    /**
     * 根据想定 ID 查询路径规划数据
     * @param scenarioId 想定 ID
     * @return
     */
    List<ScenarioRoutePlan> selectListByScenarioId(Long scenarioId);

    /**
     * 查询全局区域
     *
     * @param scenarioId 想定 ID
     * @return 区域规划数据
     */
    List<ScenarioRoutePlan> selectListGlobalRoutePlanByScenarioId(Long scenarioId);

    /**
     * 查询平台区域规划 Map
     *
     * @param scenarioId 想定 ID
     * @return 平台区域规划 map
     */
    Map<Long, ScenarioRoutePlan> selectMapPlatformRoutePlanByScenarioId(Long scenarioId);


    /**
     * 删除路径规划
     * @param routeDeleteForm 删除数据
     */
    void delete(ScenarioRouteDeleteForm routeDeleteForm);

    /**
     * 根据想定 ID 和 平台 ID 查询路径规划数据
     * @param platformId 平台 ID
     * @param scenarioId 想定 ID
     * @return 区域规划
     */
    ScenarioRoutePlan getByPlatformIdAndScenarioId(Long platformId, Long scenarioId);

    /**
     * 查询全局路径规划列表
     * @param scenarioId 想定 ID
     * @return 全局路径规划列表
     */
    List<ScenarioRoutePlanVO> selectGlobalRoutePlanVOList(Long scenarioId);

    /**
     * 转换为 VO 对象
     * @param routePlans 路径规划数据
     * @param routeWayPointMap 航点 Map
     * @return
     */
    List<ScenarioRoutePlanVO> convertScenarioRoutePlanVO(List<ScenarioRoutePlan> routePlans, Map<Long,List<ScenarioRouteWayPoint>> routeWayPointMap);

    /**
     * 查询平台路径规划数据
     * @param scenarioId 想定 ID
     * @return 平台路径规划  key : 平台ID；value : 路径规划
     */
    Map<Long, ScenarioRoutePlan> selectPlatformRoutePlanByScenarioId(Long scenarioId);

    /**
     * copy
     * @param scenarioId 想定 ID
     * @param newScenarioId 新想定 ID
     * @param versionId 版本 ID
     * @param platformId 平台 ID
     * @param newPlatformId 新平台 ID
     */
    void copy(Long scenarioId, Long newScenarioId, Long versionId,Long platformId,Long newPlatformId);

    /**
     * 修改平台初始坐标
     * @param scenarioId 想定 ID
     * @param platformId 平台 ID
     * @param longitude 经度
     * @param latitude 纬度
     */
    void updatePlatformInitialCoordinate(Long scenarioId, Long platformId, BigDecimal longitude, BigDecimal latitude);


    /**
     * 转换为航迹 VO
     * @param trackList 航迹添加数据
     * @param scenarioId 想定 ID
     * @param routePlanId 路径 ID
     * @param versionId 版本 ID
     * @return
     */
    List<RouteWayPointVO> convertWayPointList(List<TrackAddForm> trackList, Long scenarioId, Long routePlanId, Long versionId);

    /**
     * 保存平台路径规划
     * @param routeList 路径规划信息
     * @param platformId 平台 ID
     * @param scenarioId 想定 ID
     * @param versionId 版本 ID
     */
    void savePlatformRoutePlan(List<GenerateScenarioSaveRequest.RouteModel> routeList, Long platformId, Long scenarioId, Long versionId);
}
