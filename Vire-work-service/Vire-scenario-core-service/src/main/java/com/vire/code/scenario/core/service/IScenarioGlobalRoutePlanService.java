package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.global.route.ScenarioGlobalRouteAddForm;
import com.vire.code.scenario.core.entity.form.scenario.global.route.ScenarioGlobalRouteEditForm;
import com.vire.code.scenario.core.entity.form.scenario.global.route.ScenarioGlobalRouteSearchForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioGlobalRoutePlan;
import com.vire.code.scenario.core.entity.vo.scenario.route.ScenarioRoutePlanVO;

import java.util.List;

/**
 * <p>
 * 路径规划表服务类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 17:52:39
 */
public interface IScenarioGlobalRoutePlanService extends IService<ScenarioGlobalRoutePlan> {


    /**
     * 查询路径规划列表数据
     * @param scenarioGlobalRouteSearchForm 查询条件
     * @return
     */
    List<ScenarioRoutePlanVO> list(ScenarioGlobalRouteSearchForm scenarioGlobalRouteSearchForm);

    /**
     * 保存全局路径规划数据
     * @param routeAddForm 全局路径规划数据
     */
    void create(ScenarioGlobalRouteAddForm routeAddForm);

    void editRoutePlan(ScenarioGlobalRouteEditForm routeEditForm);

    void delete(Long id);



}