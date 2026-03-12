package com.vire.code.scenario.core.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.constans.CommConstants;
import com.vire.code.scenario.core.entity.form.scenario.route.ScenarioRouteAddForm;
import com.vire.code.scenario.core.entity.form.scenario.route.ScenarioRouteDeleteForm;
import com.vire.code.scenario.core.entity.form.scenario.route.ScenarioRouteEditForm;
import com.vire.code.scenario.core.entity.form.scenario.route.TrackAddForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.GenerateScenarioSaveRequest;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioRoutePlan;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioRouteWayPoint;
import com.vire.code.scenario.core.entity.vo.scenario.route.RouteWayPointVO;
import com.vire.code.scenario.core.entity.vo.scenario.route.ScenarioRoutePlanVO;
import com.vire.code.scenario.core.entity.vo.scenario.route.ScenarioRouteWayPointVO;
import com.vire.code.scenario.core.mapper.scenario.ScenarioRoutePlanMapper;
import com.vire.code.scenario.core.service.IScenarioPlatformComponentService;
import com.vire.code.scenario.core.service.IScenarioRoutePlanService;
import com.vire.code.scenario.core.service.IScenarioRouteWayPointService;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.scenario.core.utils.NumberUtils;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 路径规划表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-16 14:18:49
 */
@Service
public class ScenarioRoutePlanServiceImpl extends ServiceImpl<ScenarioRoutePlanMapper, ScenarioRoutePlan> implements IScenarioRoutePlanService {

    @Resource
    private IScenarioRouteWayPointService routeWayPointService;

    @Resource
    private IScenarioPlatformComponentService scenarioPlatformComponentService;

    @Resource
    private ScenarioCache scenarioCache;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveRoutePlan(ScenarioRouteAddForm routeAddForm) {
        Long scenarioId = routeAddForm.getScenarioId();
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        validateData(routeAddForm.getRouteName(),scenarioId,null,routeAddForm.getPlatformId());
        ScenarioRoutePlan routePlan = BeanUtil.toBean(routeAddForm, ScenarioRoutePlan.class);
        routePlan.setVersionId(scenarioId);
        save(routePlan);
        List<RouteWayPointVO> routeWayPointList = convertWayPointList(routeAddForm.getTrackList(),scenarioId,routePlan.getId(),versionId);
        List<ScenarioRouteWayPoint> routeWayPoints = BeanUtil.copyToList(routeWayPointList, ScenarioRouteWayPoint.class);
        routeWayPointService.saveBatch(routeWayPoints);
    }



    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editRoutePlan(ScenarioRouteEditForm editForm) {
        Long scenarioId = editForm.getScenarioId();
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        validateData(editForm.getRouteName(),scenarioId,editForm.getId(),editForm.getPlatformId());

        ScenarioRoutePlan routePlan = BeanUtil.toBean(editForm, ScenarioRoutePlan.class);
        updateById(routePlan);

        routeWayPointService.removeByRouteIdAndScenarioId(routePlan.getId(),routePlan.getScenarioId());
        List<RouteWayPointVO> routeWayPointList = convertWayPointList(editForm.getTrackList(),scenarioId,routePlan.getId(),versionId);
        List<ScenarioRouteWayPoint> routeWayPoints = BeanUtil.copyToList(routeWayPointList, ScenarioRouteWayPoint.class);
        routeWayPointService.saveBatch(routeWayPoints);
    }

    @Override
    public List<ScenarioRoutePlanVO> selectRoutePlanVOList(Long scenarioId) {
        List<ScenarioRoutePlan> routePlans = selectListByScenarioId(scenarioId);
        return getRouteWayPointMapAndConvertScenarioRoutePlanVO(scenarioId,routePlans);
    }

    @Override
    public List<ScenarioRoutePlan> selectListByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<ScenarioRoutePlan> queryWrapper = buildLambdaQueryWrapper(scenarioId, null);
        return list(queryWrapper);
    }

    @Override
    public List<ScenarioRoutePlan> selectListGlobalRoutePlanByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<ScenarioRoutePlan> queryWrapper = buildLambdaQueryWrapper(scenarioId, null);
        queryWrapper.isNull(ScenarioRoutePlan::getPlatformId);
        return list(queryWrapper);
    }

    @Override
    public Map<Long, ScenarioRoutePlan> selectMapPlatformRoutePlanByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<ScenarioRoutePlan> queryWrapper = buildLambdaQueryWrapper(scenarioId, null);
        queryWrapper.isNotNull(ScenarioRoutePlan::getPlatformId);
        return CollUtils.listToMap(list(queryWrapper), ScenarioRoutePlan::getPlatformId);
    }

    @Override
    public void delete(ScenarioRouteDeleteForm routeDeleteForm) {
        removeById(routeDeleteForm.getRoutePlanId());
        routeWayPointService.removeByRouteIdAndScenarioId(routeDeleteForm.getRoutePlanId(),routeDeleteForm.getScenarioId());
    }

    @Override
    public ScenarioRoutePlan getByPlatformIdAndScenarioId(Long platformId, Long scenarioId) {
        LambdaQueryWrapper<ScenarioRoutePlan> queryWrapper = buildLambdaQueryWrapper(scenarioId, platformId);
        return getOne(queryWrapper);
    }

    @Override
    public List<ScenarioRoutePlanVO> selectGlobalRoutePlanVOList(Long scenarioId) {
        List<ScenarioRoutePlan> scenarioRoutePlans = selectListGlobalRoutePlanByScenarioId(scenarioId);
        return getRouteWayPointMapAndConvertScenarioRoutePlanVO(scenarioId,scenarioRoutePlans);
    }

    @Override
    public List<ScenarioRoutePlanVO> convertScenarioRoutePlanVO(List<ScenarioRoutePlan> routePlans, Map<Long,List<ScenarioRouteWayPoint>> routeWayPointMap) {
        if (CollUtil.isEmpty(routePlans)) {
            return Collections.emptyList();
        }

        List<ScenarioRoutePlanVO> result = new ArrayList<>();

        ScenarioRoutePlanVO routeVo;
        for (ScenarioRoutePlan routePlan : routePlans) {
            routeVo = new ScenarioRoutePlanVO();
            result.add(routeVo);
            routeVo.setId(routePlan.getId());
            routeVo.setRouteName(routePlan.getRouteName());
            routeVo.setPlatformId(routePlan.getPlatformId());

            if (routeWayPointMap.containsKey(routePlan.getId())) {
                List<ScenarioRouteWayPointVO> wayPointList = new ArrayList<>();
                ScenarioRouteWayPointVO wayPointVO;
                List<ScenarioRouteWayPoint> routeWayPointList = routeWayPointMap.get(routePlan.getId());
                for (ScenarioRouteWayPoint wayPoint : routeWayPointList) {
                    wayPointVO = new ScenarioRouteWayPointVO();
                    wayPointVO.setId(wayPoint.getId());
                    wayPointVO.setAltitudeReference(wayPoint.getAltitudeReference());

                    if (ObjectUtil.isNotNull(wayPoint.getClimbRate())) {
                        wayPointVO.setClimbRate(NumberUtils.processDecimalScaleFive(wayPoint.getClimbRate()) + CommConstants.BLANK_SPACE + wayPoint.getClimbRateUnit());
                    }

                    wayPointVO.setDiveRate("0 m/s");
                    wayPointVO.setEndOfPath(wayPoint.getRouteEnd());

                    if (ObjectUtil.isNotNull(wayPoint.getAltitude())) {
                        wayPointVO.setHeight(NumberUtils.processDecimalScaleFive(wayPoint.getAltitude()) + CommConstants.BLANK_SPACE + wayPoint.getAltitudeUnit());
                    }

                    wayPointVO.setLatitude(wayPoint.getLatitude());

                    if (ObjectUtil.isNotNull(wayPoint.getLinearAcceleration())) {
                        wayPointVO.setLinearAcceleration(NumberUtils.processDecimalScaleFive(wayPoint.getLinearAcceleration()) + CommConstants.BLANK_SPACE + wayPoint.getLinearAccelerationUnit());
                    }

                    wayPointVO.setLongitude(wayPoint.getLongitude());

                    if (ObjectUtil.isNotNull(wayPoint.getRadialAcceleration())) {
                        wayPointVO.setRadialAcceleration(NumberUtils.processDecimalScaleFive(wayPoint.getRadialAcceleration()) + CommConstants.BLANK_SPACE + wayPoint.getRadialAccelerationUnit());
                    }

                    wayPointVO.setSkip(wayPoint.getSkip());

                    if (ObjectUtil.isNotNull(wayPoint.getSpeed())) {
                        wayPointVO.setSpeed(NumberUtils.processDecimalScaleFive(wayPoint.getSpeed()) + CommConstants.BLANK_SPACE + wayPoint.getSpeedUnit());
                    }
                    wayPointVO.setSwitchOnMode(wayPoint.getWaypointMode());
                    wayPointVO.setWayPointName(wayPoint.getWaypointName());
                    wayPointVO.setTurnMode(wayPoint.getTurnDirection());
                    wayPointList.add(wayPointVO);
                }
                routeVo.setTrackList(wayPointList);
            }
        }
        return result;
    }

    @Override
    public Map<Long, ScenarioRoutePlan> selectPlatformRoutePlanByScenarioId(Long scenarioId) {
        LambdaQueryWrapper<ScenarioRoutePlan> queryWrapper = buildLambdaQueryWrapper(scenarioId, null);
        queryWrapper.isNotNull(ScenarioRoutePlan::getPlatformId);
        List<ScenarioRoutePlan> routePlanList = list(queryWrapper);
        return CollUtils.listToMap(routePlanList,ScenarioRoutePlan::getPlatformId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void copy(Long scenarioId, Long newScenarioId, Long versionId,Long platformId,Long newPlatformId) {
        List<ScenarioRoutePlan> scenarioRoutePlans = selectListByScenarioIdAndPlatformId(scenarioId,platformId);
        for (ScenarioRoutePlan scenarioRoutePlan : scenarioRoutePlans) {
            Long routePlanId = scenarioRoutePlan.getId();
            scenarioRoutePlan.reset();
            scenarioRoutePlan.setScenarioId(newScenarioId);
            scenarioRoutePlan.setVersionId(versionId);
            if (ObjectUtil.isNotNull(newPlatformId)) {
                scenarioRoutePlan.setPlatformId(newPlatformId);
            }
            save(scenarioRoutePlan);
            routeWayPointService.copy(scenarioId,newScenarioId,versionId,routePlanId,scenarioRoutePlan.getId());
        }
    }

    @Override
    public void updatePlatformInitialCoordinate(Long scenarioId, Long platformId, BigDecimal longitude, BigDecimal latitude) {
        ScenarioRoutePlan scenarioRoutePlan = getByPlatformIdAndScenarioId(platformId, scenarioId);
        if (ObjectUtil.isNull(scenarioRoutePlan)) {
            return;
        }
        routeWayPointService.updatePlatformInitialCoordinate(scenarioId,scenarioRoutePlan.getId(),longitude,latitude);
    }

    private List<ScenarioRoutePlan> selectListByScenarioIdAndPlatformId(Long scenarioId,Long platformId) {
        LambdaQueryWrapper<ScenarioRoutePlan> queryWrapper = buildLambdaQueryWrapper(scenarioId, platformId);
        return list(queryWrapper);
    }

    private void validateData(String routeName,Long scenarioId,Long id,Long platformId) {
        // 校验路径名称是否存在
        validateNameExist(routeName,scenarioId,id);
        // 校验当前平台是否存在路径规划
        validatePlatformExist(scenarioId,id,platformId);
        validatePlatformExistMover(scenarioId,platformId);

    }

    private void validatePlatformExistMover(Long scenarioId, Long platformId) {
        scenarioPlatformComponentService.validateExistMover(scenarioId,platformId);
    }

    private void validatePlatformExist(Long scenarioId, Long id, Long platformId) {
        if (ObjectUtil.isNull(platformId)) {
            return;
        }
        LambdaQueryWrapper<ScenarioRoutePlan> queryWrapper = buildLambdaQueryWrapper(scenarioId, platformId);
        queryWrapper.ne(ObjectUtil.isNotNull(id),ScenarioRoutePlan::getId,id);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("该平台已添加路径规划");
        }
    }

    private void validateNameExist(String routeName, Long scenarioId,Long id) {
        LambdaQueryWrapper<ScenarioRoutePlan> queryWrapper = buildLambdaQueryWrapper(scenarioId, null);
        queryWrapper.eq(ScenarioRoutePlan::getRouteName, routeName)
                .isNull(ScenarioRoutePlan::getPlatformId)
                .ne(ObjectUtil.isNotNull(id), ScenarioRoutePlan::getId, id);

        // 平台 ID非空不计入
        if (count(queryWrapper) > 0) {
            throw new ServiceException("路径名称已存在");
        }
    }

    @Override
    public List<RouteWayPointVO> convertWayPointList(List<TrackAddForm> trackList, Long scenarioId, Long routePlanId, Long versionId) {
        if (CollUtil.isEmpty(trackList)) {
            return null;
        }
        List<RouteWayPointVO> result = new ArrayList<>();
        RouteWayPointVO wayPoint;
        int sort = 1;
        for (TrackAddForm trackAddForm : trackList) {
            wayPoint = new RouteWayPointVO();
            result.add(wayPoint);
            wayPoint.setRoutePlanId(routePlanId);
            wayPoint.setRouteEnd(trackAddForm.getEndOfPath());
            wayPoint.setScenarioId(scenarioId);
            wayPoint.setVersionId(versionId);
            wayPoint.setSort(sort++);

            // TODO 缺少入航点与出航点

            wayPoint.setWaypointName(trackAddForm.getWayPointName());
            wayPoint.setLongitude(trackAddForm.getLongitude());
            wayPoint.setLatitude(trackAddForm.getLatitude());

            String height = trackAddForm.getHeight();
            if (StrUtil.isNotBlank(height)) {
                String[] split = StrUtils.splitValidate(height, CommConstants.BLANK_SPACE, 2);
                wayPoint.setAltitude(new BigDecimal(split[0]));
                wayPoint.setAltitudeUnit(split[1]);
            }
            wayPoint.setAltitudeReference(trackAddForm.getAltitudeReference());
            wayPoint.setSkip(trackAddForm.getSkip());

            // 速度
            String speed = trackAddForm.getSpeed();
            if (StrUtil.isNotBlank(speed)) {
                String[] split = StrUtils.splitValidate(speed, CommConstants.BLANK_SPACE, 2);
                wayPoint.setSpeed(new BigDecimal(split[0]));
                wayPoint.setSpeedUnit(split[1]);
            }

            // 爬升率
            String climbRate = trackAddForm.getClimbRate();
            if (StrUtil.isNotBlank(climbRate)) {
                String[] split = StrUtils.splitValidate(climbRate, CommConstants.BLANK_SPACE, 2);
                wayPoint.setClimbRate(new BigDecimal(split[0]));
                wayPoint.setClimbRateUnit(split[1]);
            }

            // 线性加速度
            String linearAcceleration = trackAddForm.getLinearAcceleration();
            if (StrUtil.isNotBlank(linearAcceleration)) {
                String[] split = StrUtils.splitValidate(linearAcceleration, CommConstants.BLANK_SPACE, 2);
                wayPoint.setLinearAcceleration(new BigDecimal(split[0]));
                wayPoint.setLinearAccelerationUnit(split[1]);
            }

            // 径向加速度
            String radialAcceleration = trackAddForm.getRadialAcceleration();
            if (StrUtil.isNotBlank(radialAcceleration)) {
                String[] split = StrUtils.splitValidate(linearAcceleration, CommConstants.BLANK_SPACE, 2);
                wayPoint.setRadialAcceleration(new BigDecimal(split[0]));
                wayPoint.setRadialAccelerationUnit(split[1]);
            }

            wayPoint.setTurnDirection(trackAddForm.getTurnMode());
            wayPoint.setWaypointMode(trackAddForm.getSwitchOnMode());
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void savePlatformRoutePlan(List<GenerateScenarioSaveRequest.RouteModel> routeList, Long platformId, Long scenarioId, Long versionId) {
        if (CollUtils.isEmpty(routeList)) {
            return;
        }
        for (GenerateScenarioSaveRequest.RouteModel routeModel : routeList) {
            ScenarioRoutePlan scenarioRoutePlan = BeanUtil.toBean(routeModel, ScenarioRoutePlan.class);
            scenarioRoutePlan.setPlatformId(platformId);
            scenarioRoutePlan.setScenarioId(scenarioId);
            scenarioRoutePlan.setVersionId(versionId);
            save(scenarioRoutePlan);

            // 保存航路点
            List<GenerateScenarioSaveRequest.WaypointModel> waypointList = routeModel.getWaypointList();
            routeWayPointService.savePlatformWayPoint(waypointList,scenarioRoutePlan.getId(),scenarioId,versionId);
        }
    }

    private List<ScenarioRoutePlanVO> getRouteWayPointMapAndConvertScenarioRoutePlanVO(Long scenarioId,List<ScenarioRoutePlan> scenarioRoutePlanList) {
        Map<Long,List<ScenarioRouteWayPoint>> routeWayPointMap = routeWayPointService.selectMapByScenarioId(scenarioId);
        return convertScenarioRoutePlanVO(scenarioRoutePlanList,routeWayPointMap);
    }

    private LambdaQueryWrapper<ScenarioRoutePlan> buildLambdaQueryWrapper(Long scenarioId,Long platformId) {
        Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
        return Wrappers.lambdaQuery(ScenarioRoutePlan.class)
                .eq(ScenarioRoutePlan::getScenarioId, scenarioId)
                .eq(ScenarioRoutePlan::getVersionId,versionId)
                .eq(ObjectUtil.isNotNull(platformId),ScenarioRoutePlan::getPlatformId, platformId);
    }
}
