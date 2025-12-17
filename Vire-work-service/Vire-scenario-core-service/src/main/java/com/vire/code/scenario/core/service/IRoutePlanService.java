package com.vire.code.scenario.core.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.vire.code.scenario.core.entity.form.scenario.RouteAddForm;
import com.vire.code.scenario.core.entity.form.scenario.RouteEditForm;
import com.vire.code.scenario.core.entity.model.scenario.RoutePlan;
import com.vire.code.scenario.core.entity.vo.RouteVO;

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
    List<RouteVO> selectRoutePlan(String scenarioEditId);
}