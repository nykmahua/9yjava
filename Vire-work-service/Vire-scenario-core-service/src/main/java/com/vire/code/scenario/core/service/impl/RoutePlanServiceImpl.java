package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.entity.vo.RouteVO;
import com.vire.code.scenario.mapper.RoutePlanMapper;
import com.vire.code.scenario.scenario.entity.form.RouteAddForm;
import com.vire.code.scenario.scenario.entity.form.RouteEditForm;
import com.vire.code.scenario.scenario.entity.form.TrackAddForm;
import com.vire.code.scenario.scenario.entity.model.RoutePlan;
import com.vire.code.scenario.scenario.entity.vo.RouteVo;
import com.vire.code.scenario.scenario.entity.vo.TrackVo;
import com.vire.code.scenario.scenario.service.IRoutePlanService;
import com.vire.code.scenario.scenario.utils.NumberUtils;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.StrUtils;
import com.vire.code.scenario.scenario.utils.script.ScriptBlockUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveRoutePlan(RouteAddForm routeAddForm) {
        String scenarioEditId = routeAddForm.getScenarioEditId();
        ScenarioCacheUtil.OpenScenarioInfo cacheInfo = ScenarioCacheUtil.getCacheInfoAndValidate(scenarioEditId);
        validateData(routeAddForm.getRouteName(),cacheInfo.getScenarioId());
        List<RoutePlan> routePlans = convertRoutePlan(routeAddForm.getTrackList(),routeAddForm.getRouteName(),routeAddForm.getPlatformName(),cacheInfo.getScenarioId());
        saveBatch(routePlans);

        ScriptBlockUtils.writeRoutePlanScript(routePlans,cacheInfo.getLocalPath());
    }

    @Override
    public void editRoutePlan(RouteEditForm editForm) {
        String scenarioEditId = editForm.getScenarioEditId();
        ScenarioCacheUtil.OpenScenarioInfo cacheInfo = ScenarioCacheUtil.getCacheInfoAndValidate(scenarioEditId);
        validateData(editForm.getRouteName(),cacheInfo.getScenarioId());
        List<RoutePlan> routePlans = convertRoutePlan(editForm.getTrackList(),editForm.getRouteName(),editForm.getPlatformName(),cacheInfo.getScenarioId());

        if (CollUtil.isEmpty(routePlans)) {
            throw new ServiceException("编辑数据为空");
        }
        for (RoutePlan routePlan : routePlans) {
            LambdaUpdateWrapper<RoutePlan> updateWrapper = Wrappers.lambdaUpdate(RoutePlan.class)
                    .eq(RoutePlan::getRouteName, routePlan.getRouteName())
                    .eq(RoutePlan::getWaypointName, routePlan.getWaypointName());
            update(routePlan,updateWrapper);
        }
        ScriptBlockUtils.writeRoutePlanScript(routePlans,cacheInfo.getLocalPath());
    }

    @Override
    public List<RouteVO> selectRoutePlan(String scenarioEditId) {
        Long scenarioId = ScenarioCacheUtil.getScenarioId(scenarioEditId);
        List<RoutePlan> routePlans = selectRoutePlanByScenarioId(scenarioId);
        return convertRouteVo(routePlans);
    }

    private List<RouteVo> convertRouteVo(List<RoutePlan> routePlans) {
        if (CollUtil.isEmpty(routePlans)) {
            return Collections.emptyList();
        }
        List<RouteVo> result = new ArrayList<>();
        Map<String, List<RoutePlan>> routePlanMap = routePlans.stream().collect(Collectors.groupingBy(RoutePlan::getRouteName));
        RouteVo routeVo;
        for (Map.Entry<String, List<RoutePlan>> entry : routePlanMap.entrySet()) {
            String routeName = entry.getKey();
            List<RoutePlan> value = entry.getValue();
            routeVo = new RouteVo();
            result.add(routeVo);
            routeVo.setRouteName(routeName);
            String allocToPlatform = value.get(0).getAllocToPlatform();
            if (StrUtil.isNotBlank(allocToPlatform)) {
                routeVo.setPlatformName(allocToPlatform);
            }

            List<TrackVo> trackList = new ArrayList<>();
            TrackVo trackVo;
            for (RoutePlan routePlan : value) {
                trackVo = new TrackVo();
                trackVo.setAltitudeReference(routePlan.getAltitudeReference());

                if (ObjectUtil.isNotNull(routePlan.getClimbRate())) {
                    trackVo.setClimbRate(NumberUtils.processDecimalScaleFive(routePlan.getClimbRate()) + " " + routePlan.getClimbRateUnit());
                }

                trackVo.setDiveRate("0 m/s");
                trackVo.setEndOfPath(routePlan.getRouteEnd());

                if (ObjectUtil.isNotNull(routePlan.getAltitude())) {
                    trackVo.setHeight(NumberUtils.processDecimalScaleFive(routePlan.getAltitude()) + " " + routePlan.getAltitudeUnit());
                }

                trackVo.setLatitude(routePlan.getLatitude());

                if (ObjectUtil.isNotNull(routePlan.getLinearAcceleration())) {
                    trackVo.setLinearAcceleration(NumberUtils.processDecimalScaleFive(routePlan.getLinearAcceleration()) + " " + routePlan.getLinearAccelerationUnit());
                }

                trackVo.setLongitude(routePlan.getLongitude());

                if (ObjectUtil.isNotNull(routePlan.getRadialAcceleration())) {
                    trackVo.setRadialAcceleration(NumberUtils.processDecimalScaleFive(routePlan.getRadialAcceleration()) + " " + routePlan.getRadialAccelerationUnit());
                }

                trackVo.setSkip(routePlan.getSkip());

                if (ObjectUtil.isNotNull(routePlan.getSpeed())) {
                    trackVo.setSpeed(NumberUtils.processDecimalScaleFive(routePlan.getSpeed()) + " " + routePlan.getSpeedUnit());
                }

                trackVo.setSwitchOnMode(routePlan.getWaypointMode());
                trackVo.setTrajectoryName(routePlan.getWaypointName());
                trackVo.setTurnMode(routePlan.getTurnDirection());
                trackList.add(trackVo);
            }
            routeVo.setTrackList(trackList);
        }
        return result;
    }

    private List<RoutePlan> selectRoutePlanByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<RoutePlan> queryWrapper = Wrappers.lambdaQuery(RoutePlan.class)
                .eq(RoutePlan::getScenarioId, scenarioId);
        return list(queryWrapper);
    }

    private void validateData(String routeName,Long scenarioId) {
        // 校验路径名称是否存在
        validateNameExist(routeName,scenarioId);
        // TODO 校验平台是否有移动组件
    }

    private void validateNameExist(String routeName, Long scenarioId) {
        Wrappers.lambdaQuery(RoutePlan.class)
                .eq(RoutePlan::getRouteName,routeName)
                .eq(ObjectUtil.isNotNull(scenarioId),RoutePlan::getScenarioId,scenarioId)
                .eq(RoutePlan::getIsDelete,"0");
    }

    private List<RoutePlan> convertRoutePlan(List<TrackAddForm> trackList,String routeName,String platformName,Long scenarioId) {
        if (CollUtil.isEmpty(trackList)) {
            return null;
        }

        List<RoutePlan> result = new ArrayList<>();
        RoutePlan routePlan;
        for (TrackAddForm trackAddForm : trackList) {
            routePlan = new RoutePlan();
            result.add(routePlan);
            routePlan.setRouteName(routeName);
            routePlan.setRouteEnd(trackAddForm.getEndOfPath());
            routePlan.setAllocToPlatform(platformName);
            routePlan.setScenarioId(scenarioId);

            // TODO 缺少入航点与出航点

            routePlan.setWaypointName(trackAddForm.getTrajectoryName());
            routePlan.setLongitude(trackAddForm.getLongitude());
            routePlan.setLatitude(trackAddForm.getLatitude());

            String height = trackAddForm.getHeight();
            if (StrUtil.isNotBlank(height)) {
                String[] split = StrUtils.splitValidate(height, " ", 2);
                routePlan.setAltitude(new BigDecimal(split[0]));
                routePlan.setAltitudeUnit(split[1]);
            }
            routePlan.setAltitudeReference(trackAddForm.getAltitudeReference());
            routePlan.setSkip(trackAddForm.getSkip());

            // 速度
            String speed = trackAddForm.getSpeed();
            if (StrUtil.isNotBlank(speed)) {
                String[] split = StrUtils.splitValidate(speed, " ", 2);
                routePlan.setSpeed(new BigDecimal(split[0]));
                routePlan.setSpeedUnit(split[1]);
            }

            // 爬升率
            String climbRate = trackAddForm.getClimbRate();
            if (StrUtil.isNotBlank(climbRate)) {
                String[] split = StrUtils.splitValidate(climbRate, " ", 2);
                routePlan.setClimbRate(new BigDecimal(split[0]));
                routePlan.setClimbRateUnit(split[1]);
            }

            // 线性加速度
            String linearAcceleration = trackAddForm.getLinearAcceleration();
            if (StrUtil.isNotBlank(linearAcceleration)) {
                String[] split = StrUtils.splitValidate(linearAcceleration, " ", 2);
                routePlan.setLinearAcceleration(new BigDecimal(split[0]));
                routePlan.setLinearAccelerationUnit(split[1]);
            }

            // 径向加速度
            String radialAcceleration = trackAddForm.getRadialAcceleration();
            if (StrUtil.isNotBlank(radialAcceleration)) {
                String[] split = StrUtils.splitValidate(linearAcceleration, " ", 2);
                routePlan.setRadialAcceleration(new BigDecimal(split[0]));
                routePlan.setRadialAccelerationUnit(split[1]);
            }

            routePlan.setTurnDirection(trackAddForm.getTurnMode());
            routePlan.setWaypointMode(trackAddForm.getSwitchOnMode());
        }
        return result;
    }
}
