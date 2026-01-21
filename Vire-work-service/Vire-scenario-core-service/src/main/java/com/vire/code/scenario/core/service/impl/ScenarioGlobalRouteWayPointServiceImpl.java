package com.vire.code.scenario.core.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioGlobalRouteWayPoint;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioRouteWayPoint;
import com.vire.code.scenario.core.mapper.scenario.ScenarioGlobalRouteWayPointMapper;
import com.vire.code.scenario.core.service.IScenarioGlobalRouteWayPointService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 全局路径规划航点表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 17:52:39
 */
@Service
public class ScenarioGlobalRouteWayPointServiceImpl extends ServiceImpl<ScenarioGlobalRouteWayPointMapper, ScenarioGlobalRouteWayPoint> implements IScenarioGlobalRouteWayPointService {


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(List<ScenarioGlobalRouteWayPoint> routeWayPoints, Long id) {
        delete(id);
        saveBatch(routeWayPoints);
    }

    @Override
    public void delete(Long id) {
        LambdaQueryWrapper<ScenarioGlobalRouteWayPoint> queryWrapper = Wrappers.lambdaQuery(ScenarioGlobalRouteWayPoint.class)
                .eq(ScenarioGlobalRouteWayPoint::getRoutePlanId, id);
        remove(queryWrapper);
    }

    @Override
    public Map<Long, List<ScenarioGlobalRouteWayPoint>> selectMap() {
        List<ScenarioGlobalRouteWayPoint> list = list();
        return CollUtils.groupBy(list,ScenarioGlobalRouteWayPoint::getRoutePlanId);
    }
}
