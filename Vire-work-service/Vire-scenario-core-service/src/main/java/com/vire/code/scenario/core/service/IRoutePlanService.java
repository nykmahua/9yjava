package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.route.RouteAddForm;
import com.vire.code.scenario.core.entity.form.scenario.route.RouteDeleteForm;
import com.vire.code.scenario.core.entity.form.scenario.route.RouteEditForm;
import com.vire.code.scenario.core.entity.model.scenario.RoutePlan;
import com.vire.code.scenario.core.entity.vo.RouteVO;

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
public interface IRoutePlanService extends IService<RoutePlan> {


    /**
     * 保存路径规划
     * @param routeAddForm
     */
    void saveRoutePlan(RouteAddForm routeAddForm);

    /**
     * 编辑路径规划
     * @param editForm
     */
    void editRoutePlan(RouteEditForm editForm);

    /**
     * 查询想定路径规划数据
     * @param scenarioId 想定编辑 ID
     * @return
     */
    List<RouteVO> selectRoutePlanVOList(Long scenarioId);

    /**
     * 根据想定 ID 查询路径规划数据
     * @param scenarioId 想定 ID
     * @return
     */
    List<RoutePlan> selectListByScenarioId(Long scenarioId);

    /**
     * 查询全局区域
     *
     * @param scenarioId 想定 ID
     * @return 区域规划数据
     */
    List<RoutePlan> selectListGlobalRoutePlanByScenarioId(Long scenarioId);

    /**
     * 查询平台区域规划 Map
     *
     * @param scenarioId 想定 ID
     * @return 平台区域规划 map
     */
    Map<Long,RoutePlan> selectMapPlatformRoutePlanByScenarioId(Long scenarioId);


    /**
     * 删除路径规划
     * @param routeDeleteForm 删除数据
     */
    void delete(RouteDeleteForm routeDeleteForm);
}