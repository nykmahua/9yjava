package com.vire.code.scenario.core.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.core.entity.model.scenario.RouteWayPoint;
import com.vire.code.scenario.core.mapper.scenario.RouteWayPointMapper;
import com.vire.code.scenario.core.service.IRouteWayPointService;
import com.vire.code.scenario.core.utils.CollUtils;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 路径规划航点表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-23 14:27:17
 */
@Service
public class RouteWayPointServiceImpl extends ServiceImpl<RouteWayPointMapper, RouteWayPoint> implements IRouteWayPointService {


    @Override
    public void removeByRouteIdAndScenarioId(Long routePlanId, Long scenarioId) {
        LambdaQueryWrapper<RouteWayPoint> queryWrapper = Wrappers.lambdaQuery(RouteWayPoint.class)
                .eq(RouteWayPoint::getRoutePlanId, routePlanId)
                .eq(RouteWayPoint::getScenarioId, scenarioId);
        remove(queryWrapper);
    }

    @Override
    public Map<Long, List<RouteWayPoint>> selectMapByScenarioId(Long scenarioId) {
        List<RouteWayPoint> routeWayPointList = selectListByScenarioId(scenarioId);
        return CollUtils.groupBy(routeWayPointList,RouteWayPoint::getRoutePlanId);
    }

    private List<RouteWayPoint> selectListByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<RouteWayPoint> queryWrapper = Wrappers.lambdaQuery(RouteWayPoint.class)
                .eq(RouteWayPoint::getScenarioId, scenarioId);
        return list(queryWrapper);
    }

}
