package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.core.entity.form.scenario.scenario.GenerateScenarioSaveRequest;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioRouteWayPoint;
import com.vire.code.scenario.core.mapper.scenario.ScenarioRouteWayPointMapper;
import com.vire.code.scenario.core.service.IScenarioRouteWayPointService;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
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
public class ScenarioRouteWayPointServiceImpl extends ServiceImpl<ScenarioRouteWayPointMapper, ScenarioRouteWayPoint> implements IScenarioRouteWayPointService {

    @Resource
    private ScenarioCache scenarioCache;


    @Override
    public void removeByRouteIdAndScenarioId(Long routePlanId, Long scenarioId) {
        LambdaQueryWrapper<ScenarioRouteWayPoint> queryWrapper = buildLambdaQueryWrapper(scenarioId, routePlanId);
        remove(queryWrapper);
    }

    @Override
    public Map<Long, List<ScenarioRouteWayPoint>> selectMapByScenarioId(Long scenarioId) {
        List<ScenarioRouteWayPoint> routeWayPointList = selectListByScenarioId(scenarioId);
        return CollUtils.groupBy(routeWayPointList, ScenarioRouteWayPoint::getRoutePlanId);
    }

    @Override
    public List<ScenarioRouteWayPoint> selectListByScenarioIdAndRoutePlanId(Long scenarioId, Long routePlanId) {
        LambdaQueryWrapper<ScenarioRouteWayPoint> queryWrapper = buildLambdaQueryWrapper(scenarioId, routePlanId);
        return list(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copy(Long scenarioId, Long newScenarioId, Long versionId, Long routePlanId, Long newRoutePlanId) {
        List<ScenarioRouteWayPoint> routeWayPoints = selectListByScenarioIdAndRoutePlanId(scenarioId, routePlanId);
        if (CollUtils.isEmpty(routeWayPoints)) {
            return;
        }
        for (ScenarioRouteWayPoint routeWayPoint : routeWayPoints) {
            routeWayPoint.reset();
            routeWayPoint.setScenarioId(newScenarioId);
            routeWayPoint.setVersionId(versionId);
            routeWayPoint.setRoutePlanId(newRoutePlanId);
        }
        saveBatch(routeWayPoints);
    }

    @Override
    public void updatePlatformInitialCoordinate(Long scenarioId, Long routePlanId, BigDecimal longitude, BigDecimal latitude) {
        LambdaQueryWrapper<ScenarioRouteWayPoint> queryWrapper = buildLambdaQueryWrapper(scenarioId, routePlanId);
        queryWrapper.eq(ScenarioRouteWayPoint::getSort,1);
        ScenarioRouteWayPoint scenarioRouteWayPoint = getOne(queryWrapper);

        scenarioRouteWayPoint.setLongitude(longitude);
        scenarioRouteWayPoint.setLatitude(latitude);
        updateById(scenarioRouteWayPoint);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void savePlatformWayPoint(List<GenerateScenarioSaveRequest.WaypointModel> waypointList, Long routePlanId, Long scenarioId, Long versionId) {
        if (CollUtils.isEmpty(waypointList)) {
            return;
        }
        List<ScenarioRouteWayPoint> scenarioRouteWayPointList = new ArrayList<>();
        for (GenerateScenarioSaveRequest.WaypointModel waypointModel : waypointList) {
            ScenarioRouteWayPoint routeWayPoint = BeanUtil.toBean(waypointModel, ScenarioRouteWayPoint.class);
            routeWayPoint.setRoutePlanId(routePlanId);
            routeWayPoint.setScenarioId(scenarioId);
            routeWayPoint.setVersionId(versionId);
            scenarioRouteWayPointList.add(routeWayPoint);
        }
        saveBatch(scenarioRouteWayPointList);
    }

    private List<ScenarioRouteWayPoint> selectListByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<ScenarioRouteWayPoint> queryWrapper = buildLambdaQueryWrapper(scenarioId, null);
        return list(queryWrapper);
    }

    private LambdaQueryWrapper<ScenarioRouteWayPoint> buildLambdaQueryWrapper(Long scenarioId,Long routePlanId) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        return Wrappers.lambdaQuery(ScenarioRouteWayPoint.class)
                .eq(ScenarioRouteWayPoint::getScenarioId, scenarioId)
                .eq(ScenarioRouteWayPoint::getVersionId,versionId)
                .eq(ObjectUtil.isNotNull(routePlanId),ScenarioRouteWayPoint::getRoutePlanId,routePlanId);
    }

}
