package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.entity.form.scenario.route.RouteAddForm;
import com.vire.code.scenario.core.entity.form.scenario.route.RouteDeleteForm;
import com.vire.code.scenario.core.entity.form.scenario.route.RouteEditForm;
import com.vire.code.scenario.core.entity.form.scenario.route.TrackAddForm;
import com.vire.code.scenario.core.entity.model.scenario.RoutePlan;
import com.vire.code.scenario.core.entity.model.scenario.RouteWayPoint;
import com.vire.code.scenario.core.entity.vo.RouteVO;
import com.vire.code.scenario.core.entity.vo.scenario.route.TrackVO;
import com.vire.code.scenario.core.mapper.scenario.RoutePlanMapper;
import com.vire.code.scenario.core.service.IRoutePlanService;
import com.vire.code.scenario.core.service.IRouteWayPointService;
import com.vire.code.scenario.core.utils.CollUtils;
import com.vire.code.scenario.core.utils.NumberUtils;
import com.vire.code.scenario.core.utils.StrUtils;
import com.vire.code.scenario.core.utils.scripts.ScriptBlockUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 路径规划表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-16 14:18:49
 */
@Service
public class RoutePlanServiceImpl extends ServiceImpl<RoutePlanMapper, RoutePlan> implements IRoutePlanService {

    @Resource
    private IRouteWayPointService routeWayPointService;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveRoutePlan(RouteAddForm routeAddForm) {
        Long scenarioId = routeAddForm.getScenarioId();
        validateData(routeAddForm.getRouteName(),scenarioId,null);
        RoutePlan routePlan = BeanUtil.toBean(routeAddForm, RoutePlan.class);
        save(routePlan);
        List<RouteWayPoint> routeWayPointList = convertWayPointList(routeAddForm.getTrackList(),scenarioId);
        routeWayPointService.saveBatch(routeWayPointList);
    }



    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editRoutePlan(RouteEditForm editForm) {
        Long scenarioId = editForm.getScenarioId();
        validateData(editForm.getRouteName(),scenarioId,editForm.getId());

        RoutePlan routePlan = BeanUtil.toBean(editForm, RoutePlan.class);
        updateById(routePlan);

        routeWayPointService.removeByRouteIdAndScenarioId(routePlan.getId(),routePlan.getScenarioId());
        List<RouteWayPoint> routeWayPointList = convertWayPointList(editForm.getTrackList(),scenarioId);
        routeWayPointService.saveBatch(routeWayPointList);
    }

    @Override
    public List<RouteVO> selectRoutePlanVOList(Long scenarioId) {
        List<RoutePlan> routePlans = selectListByScenarioId(scenarioId);
        Map<Long,List<RouteWayPoint>> routeWayPointMap = routeWayPointService.selectMapByScenarioId(scenarioId);
        return convertRouteVO(routePlans,routeWayPointMap);
    }

    @Override
    public List<RoutePlan> selectListByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<RoutePlan> queryWrapper = Wrappers.lambdaQuery(RoutePlan.class)
                .eq(RoutePlan::getScenarioId, scenarioId);
        return list(queryWrapper);
    }

    @Override
    public List<RoutePlan> selectListGlobalRoutePlanByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<RoutePlan> queryWrapper = Wrappers.lambdaQuery(RoutePlan.class)
                .eq(RoutePlan::getScenarioId, scenarioId)
                .isNull(RoutePlan::getAllocToPlatform);
        return list(queryWrapper);
    }

    @Override
    public Map<Long, RoutePlan> selectMapPlatformRoutePlanByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<RoutePlan> queryWrapper = Wrappers.lambdaQuery(RoutePlan.class)
                .eq(RoutePlan::getScenarioId, scenarioId)
                .isNotNull(RoutePlan::getAllocToPlatform);
        List<RoutePlan> routePlanList = list(queryWrapper);
        return CollUtils.listToMap(routePlanList,RoutePlan::getAllocToPlatform);
    }

    @Override
    public void delete(RouteDeleteForm routeDeleteForm) {
        removeByRouteNameAndScenarioId(routeDeleteForm.getRouteName(),routeDeleteForm.getScenarioId());
    }

    private void removeByRouteNameAndScenarioId(String routeName,Long scenarioId) {
        LambdaQueryWrapper<RoutePlan> queryWrapper = Wrappers.lambdaQuery(RoutePlan.class)
                .eq(RoutePlan::getScenarioId, scenarioId)
                .eq(RoutePlan::getRouteName, routeName);
        remove(queryWrapper);
    }

    private List<RouteVO> convertRouteVO(List<RoutePlan> routePlans,Map<Long,List<RouteWayPoint>> routeWayPointMap) {
        if (CollUtil.isEmpty(routePlans)) {
            return Collections.emptyList();
        }

        List<RouteVO> result = new ArrayList<>();

        RouteVO routeVo;
        for (RoutePlan routePlan : routePlans) {
            routeVo = new RouteVO();
            result.add(routeVo);
            routeVo.setRouteName(routePlan.getRouteName());
            routeVo.setPlatformId(routePlan.getAllocToPlatform());

            if (routeWayPointMap.containsKey(routePlan.getId())) {
                List<TrackVO> trackList = new ArrayList<>();
                TrackVO trackVo;
                List<RouteWayPoint> routeWayPointList = routeWayPointMap.get(routePlan.getId());
                for (RouteWayPoint wayPoint : routeWayPointList) {
                    trackVo = new TrackVO();
                    trackVo.setAltitudeReference(wayPoint.getAltitudeReference());

                    if (ObjectUtil.isNotNull(wayPoint.getClimbRate())) {
                        trackVo.setClimbRate(NumberUtils.processDecimalScaleFive(wayPoint.getClimbRate()) + " " + wayPoint.getClimbRateUnit());
                    }

                    trackVo.setDiveRate("0 m/s");
                    trackVo.setEndOfPath(wayPoint.getRouteEnd());

                    if (ObjectUtil.isNotNull(wayPoint.getAltitude())) {
                        trackVo.setHeight(NumberUtils.processDecimalScaleFive(wayPoint.getAltitude()) + " " + wayPoint.getAltitudeUnit());
                    }

                    trackVo.setLatitude(wayPoint.getLatitude());

                    if (ObjectUtil.isNotNull(wayPoint.getLinearAcceleration())) {
                        trackVo.setLinearAcceleration(NumberUtils.processDecimalScaleFive(wayPoint.getLinearAcceleration()) + " " + wayPoint.getLinearAccelerationUnit());
                    }

                    trackVo.setLongitude(wayPoint.getLongitude());

                    if (ObjectUtil.isNotNull(wayPoint.getRadialAcceleration())) {
                        trackVo.setRadialAcceleration(NumberUtils.processDecimalScaleFive(wayPoint.getRadialAcceleration()) + " " + wayPoint.getRadialAccelerationUnit());
                    }

                    trackVo.setSkip(wayPoint.getSkip());

                    if (ObjectUtil.isNotNull(wayPoint.getSpeed())) {
                        trackVo.setSpeed(NumberUtils.processDecimalScaleFive(wayPoint.getSpeed()) + " " + wayPoint.getSpeedUnit());
                    }
                    trackVo.setSwitchOnMode(wayPoint.getWaypointMode());
                    trackVo.setTrajectoryName(wayPoint.getWaypointName());
                    trackVo.setTurnMode(wayPoint.getTurnDirection());
                    trackList.add(trackVo);
                }
                routeVo.setTrackList(trackList);
            }
        }
        return result;
    }

    private void validateData(String routeName,Long scenarioId,Long id) {
        // 校验路径名称是否存在
        validateNameExist(routeName,scenarioId,id);
        // TODO 校验平台是否有移动组件
    }

    private void validateNameExist(String routeName, Long scenarioId,Long id) {
        LambdaQueryWrapper<RoutePlan> queryWrapper = Wrappers.lambdaQuery(RoutePlan.class)
                .eq(RoutePlan::getRouteName, routeName)
                .eq(ObjectUtil.isNotNull(scenarioId), RoutePlan::getScenarioId, scenarioId)
                .isNull(RoutePlan::getAllocToPlatform)
                .ne(ObjectUtil.isNotNull(id), RoutePlan::getId, id);

        // 平台 ID非空不计入 allocToPlatform
        if (count(queryWrapper) > 0) {
            throw new ServiceException("路径名称已存在");
        }
    }

    private List<RouteWayPoint> convertWayPointList(List<TrackAddForm> trackList, Long scenarioId) {
        if (CollUtil.isEmpty(trackList)) {
            return null;
        }
        List<RouteWayPoint> result = new ArrayList<>();
        RouteWayPoint wayPoint;
        for (TrackAddForm trackAddForm : trackList) {
            wayPoint = new RouteWayPoint();
            result.add(wayPoint);
            wayPoint.setRouteEnd(trackAddForm.getEndOfPath());
            wayPoint.setScenarioId(scenarioId);

            // TODO 缺少入航点与出航点

            wayPoint.setWaypointName(trackAddForm.getTrajectoryName());
            wayPoint.setLongitude(trackAddForm.getLongitude());
            wayPoint.setLatitude(trackAddForm.getLatitude());

            String height = trackAddForm.getHeight();
            if (StrUtil.isNotBlank(height)) {
                String[] split = StrUtils.splitValidate(height, " ", 2);
                wayPoint.setAltitude(new BigDecimal(split[0]));
                wayPoint.setAltitudeUnit(split[1]);
            }
            wayPoint.setAltitudeReference(trackAddForm.getAltitudeReference());
            wayPoint.setSkip(trackAddForm.getSkip());

            // 速度
            String speed = trackAddForm.getSpeed();
            if (StrUtil.isNotBlank(speed)) {
                String[] split = StrUtils.splitValidate(speed, " ", 2);
                wayPoint.setSpeed(new BigDecimal(split[0]));
                wayPoint.setSpeedUnit(split[1]);
            }

            // 爬升率
            String climbRate = trackAddForm.getClimbRate();
            if (StrUtil.isNotBlank(climbRate)) {
                String[] split = StrUtils.splitValidate(climbRate, " ", 2);
                wayPoint.setClimbRate(new BigDecimal(split[0]));
                wayPoint.setClimbRateUnit(split[1]);
            }

            // 线性加速度
            String linearAcceleration = trackAddForm.getLinearAcceleration();
            if (StrUtil.isNotBlank(linearAcceleration)) {
                String[] split = StrUtils.splitValidate(linearAcceleration, " ", 2);
                wayPoint.setLinearAcceleration(new BigDecimal(split[0]));
                wayPoint.setLinearAccelerationUnit(split[1]);
            }

            // 径向加速度
            String radialAcceleration = trackAddForm.getRadialAcceleration();
            if (StrUtil.isNotBlank(radialAcceleration)) {
                String[] split = StrUtils.splitValidate(linearAcceleration, " ", 2);
                wayPoint.setRadialAcceleration(new BigDecimal(split[0]));
                wayPoint.setRadialAccelerationUnit(split[1]);
            }

            wayPoint.setTurnDirection(trackAddForm.getTurnMode());
            wayPoint.setWaypointMode(trackAddForm.getSwitchOnMode());
        }
        return result;
    }
}
