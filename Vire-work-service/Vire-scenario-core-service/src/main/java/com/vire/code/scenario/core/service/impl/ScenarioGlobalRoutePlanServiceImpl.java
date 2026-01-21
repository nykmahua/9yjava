package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.entity.form.scenario.global.route.ScenarioGlobalRouteAddForm;
import com.vire.code.scenario.core.entity.form.scenario.global.route.ScenarioGlobalRouteEditForm;
import com.vire.code.scenario.core.entity.form.scenario.global.route.ScenarioGlobalRouteSearchForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioGlobalRoutePlan;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioGlobalRouteWayPoint;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioRoutePlan;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioRouteWayPoint;
import com.vire.code.scenario.core.entity.vo.scenario.route.RouteWayPointVO;
import com.vire.code.scenario.core.entity.vo.scenario.route.ScenarioRoutePlanVO;
import com.vire.code.scenario.core.mapper.scenario.ScenarioGlobalRoutePlanMapper;
import com.vire.code.scenario.core.service.IScenarioGlobalRoutePlanService;
import com.vire.code.scenario.core.service.IScenarioGlobalRouteWayPointService;
import com.vire.code.scenario.core.service.IScenarioRoutePlanService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 路径规划表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 17:52:39
 */
@Service
public class ScenarioGlobalRoutePlanServiceImpl extends ServiceImpl<ScenarioGlobalRoutePlanMapper, ScenarioGlobalRoutePlan> implements IScenarioGlobalRoutePlanService {

    @Resource
    private IScenarioRoutePlanService scenarioRoutePlanService;

    @Resource
    private IScenarioGlobalRouteWayPointService scenarioGlobalRouteWayPointService;

    @Override
    public List<ScenarioRoutePlanVO> list(ScenarioGlobalRouteSearchForm scenarioGlobalRouteSearchForm) {
        List<ScenarioGlobalRoutePlan> scenarioGlobalRoutePlans = list();
        List<ScenarioRoutePlan> scenarioRoutePlans = BeanUtil.copyToList(scenarioGlobalRoutePlans, ScenarioRoutePlan.class);
        Map<Long,List<ScenarioGlobalRouteWayPoint>> routeWayPointMap =  scenarioGlobalRouteWayPointService.selectMap();

        Map<Long,List<ScenarioRouteWayPoint>> scenarioRouteWayPointMap = new HashMap<>();
        for (Map.Entry<Long, List<ScenarioGlobalRouteWayPoint>> entry : routeWayPointMap.entrySet()) {
            Long key = entry.getKey();
            List<ScenarioGlobalRouteWayPoint> value = entry.getValue();
            List<ScenarioRouteWayPoint> routeWayPoints = BeanUtil.copyToList(value, ScenarioRouteWayPoint.class);
            scenarioRouteWayPointMap.put(key,routeWayPoints);
        }
        return scenarioRoutePlanService.convertScenarioRoutePlanVO(scenarioRoutePlans,scenarioRouteWayPointMap);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(ScenarioGlobalRouteAddForm routeAddForm) {
        validateNameExist(routeAddForm.getRouteName(),null);
        ScenarioGlobalRoutePlan routePlan = BeanUtil.toBean(routeAddForm, ScenarioGlobalRoutePlan.class);
        save(routePlan);
        List<RouteWayPointVO> routeWayPointList = scenarioRoutePlanService.convertWayPointList(routeAddForm.getTrackList(),null,routePlan.getId(),null);
        List<ScenarioGlobalRouteWayPoint> routeWayPoints = BeanUtil.copyToList(routeWayPointList, ScenarioGlobalRouteWayPoint.class);
        scenarioGlobalRouteWayPointService.saveBatch(routeWayPoints);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editRoutePlan(ScenarioGlobalRouteEditForm routeEditForm) {
        validateNameExist(routeEditForm.getRouteName(),routeEditForm.getId());

        ScenarioGlobalRoutePlan routePlan = BeanUtil.toBean(routeEditForm, ScenarioGlobalRoutePlan.class);
        updateById(routePlan);

        List<RouteWayPointVO> routeWayPointList = scenarioRoutePlanService.convertWayPointList(routeEditForm.getTrackList(),null,routePlan.getId(),null);
        List<ScenarioGlobalRouteWayPoint> routeWayPoints = BeanUtil.copyToList(routeWayPointList, ScenarioGlobalRouteWayPoint.class);
        scenarioGlobalRouteWayPointService.update(routeWayPoints,routeEditForm.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        removeById(id);
        scenarioGlobalRouteWayPointService.delete(id);
    }


    private void validateNameExist(String routeName, Long id) {
        LambdaQueryWrapper<ScenarioGlobalRoutePlan> queryWrapper = Wrappers.lambdaQuery(ScenarioGlobalRoutePlan.class)
                .eq(ScenarioGlobalRoutePlan::getRouteName, routeName)
                .ne(ObjectUtil.isNotNull(id), ScenarioGlobalRoutePlan::getId, id);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("区域规划路径不能为空");
        }
    }
}
