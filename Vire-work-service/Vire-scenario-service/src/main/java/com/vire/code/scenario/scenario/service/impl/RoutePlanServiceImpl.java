package com.vire.code.scenario.scenario.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.scenario.mapper.RoutePlanMapper;
import com.vire.code.scenario.scenario.entity.convert.IRoutePlanConvert;
import com.vire.code.scenario.scenario.entity.form.RouteAddForm;
import com.vire.code.scenario.scenario.entity.form.TrackAddForm;
import com.vire.code.scenario.scenario.entity.model.RoutePlan;
import com.vire.code.scenario.scenario.service.IRoutePlanService;
import com.vire.code.scenario.scenario.utils.StrUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import javax.validation.constraints.NotEmpty;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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
    private IRoutePlanConvert routePlanConvert;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveRoutePlan(RouteAddForm routeAddForm) {
        validateData(routeAddForm);
        List<RoutePlan> routePlans = convertRoutePlan(routeAddForm);
        saveBatch(routePlans);

        // TODO 写入脚本
    }

    private void validateData(RouteAddForm routeAddForm) {
        // 校验路径名称是否存在
        validateNameExist(routeAddForm.getRouteName(),null);
        // TODO 校验平台是否有移动组件
    }

    private void validateNameExist(String routeName, Long id) {
        Wrappers.lambdaQuery(RoutePlan.class)
                .eq(RoutePlan::getRouteName,routeName)
                .eq(ObjectUtil.isNotNull(id),RoutePlan::getId,id)
                .eq(RoutePlan::getIsDelete,"0");
    }

    private List<RoutePlan> convertRoutePlan(RouteAddForm routeAddForm) {
        List<TrackAddForm> trackList = routeAddForm.getTrackList();
        if (CollUtil.isEmpty(trackList)) {
            return null;
        }

        List<RoutePlan> result = new ArrayList<>();
        RoutePlan routePlan;
        String routeName = routeAddForm.getRouteName();
        String platformName = routeAddForm.getPlatformName();
        for (TrackAddForm trackAddForm : trackList) {
            routePlan = new RoutePlan();
            result.add(routePlan);
            routePlan.setRouteName(routeName);
            routePlan.setRouteEnd(trackAddForm.getEndOfPath());
            routePlan.setAllocToPlatform(platformName);

            // TODO 缺少入航点与出航点

            routePlan.setWaypointName(trackAddForm.getTrajectoryName());
            routePlan.setLogitude(trackAddForm.getLongitude());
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
