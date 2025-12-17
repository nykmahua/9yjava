package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.scenario.entity.form.RouteAddForm;
import com.vire.code.scenario.scenario.entity.form.RouteEditForm;
import com.vire.code.scenario.scenario.entity.model.RoutePlan;
import com.vire.code.scenario.scenario.entity.vo.RouteVo;

import java.util.List;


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
     * @param scenarioEditId 想定编辑 ID
     * @return
     */
    List<RouteVo> selectRoutePlan(String scenarioEditId);
}