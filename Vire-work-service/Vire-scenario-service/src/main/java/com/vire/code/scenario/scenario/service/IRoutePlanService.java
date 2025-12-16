package com.vire.code.scenario.scenario.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.scenario.entity.form.RouteAddForm;
import com.vire.code.scenario.scenario.entity.model.RoutePlan;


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
}