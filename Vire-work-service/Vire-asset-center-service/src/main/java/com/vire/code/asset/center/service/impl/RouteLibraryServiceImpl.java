package com.vire.code.asset.center.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vire.code.asset.center.entity.form.route.*;
import com.vire.code.asset.center.entity.model.AreaLibrary;
import com.vire.code.asset.center.entity.model.AreaLibraryBoundaryPoint;
import com.vire.code.asset.center.entity.vo.area.AreaLibraryVO;
import com.vire.code.base.constants.CommonConstants;
import com.vire.code.base.entity.Point;
import com.vire.code.base.utils.CollUtils;
import com.vire.code.base.utils.GeoDistanceUtils;
import com.vire.code.base.utils.NumberUtils;
import com.vire.code.base.utils.StrUtils;
import com.vire.code.exception.ServiceException;
import com.vire.code.asset.center.entity.model.RouteLibrary;
import com.vire.code.asset.center.entity.model.RouteLibraryWayPoint;
import com.vire.code.asset.center.entity.vo.route.RouteLibraryVO;
import com.vire.code.asset.center.entity.vo.route.RouteLibraryWayPointVO;
import com.vire.code.asset.center.mapper.RouteLibraryMapper;
import com.vire.code.asset.center.service.IRouteLibraryService;
import com.vire.code.asset.center.service.IRouteLibraryWayPointService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;

/**
 * <p>
 * 路径规划表服务实现类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 17:52:39
 */
@Service
public class RouteLibraryServiceImpl extends ServiceImpl<RouteLibraryMapper, RouteLibrary> implements IRouteLibraryService {


    @Resource
    private IRouteLibraryWayPointService routeLibraryWayPointService;

    @Override
    public Page<RouteLibraryVO> selectPage(Page<RouteLibrary> page, RouteLibrarySearchForm routeLibrarySearchForm) {
        LambdaQueryWrapper<RouteLibrary> queryWrapper = buildLambdaQueryWrapper(routeLibrarySearchForm.getRouteName());
        Page<RouteLibrary> libraryPage = page(page, queryWrapper);
        List<RouteLibrary> records = libraryPage.getRecords();
        Page<RouteLibraryVO> resultPage = new Page<>(libraryPage.getCurrent(),libraryPage.getSize(),libraryPage.getTotal());
        if (CollUtils.isNotEmpty(records)) {
            Map<Long, List<RouteLibraryWayPoint>> routeLibraryWayPointMap = routeLibraryWayPointService.selectMap();
            List<RouteLibraryVO> areaLibraryList = convertScenarioRoutePlanVO(records, routeLibraryWayPointMap);
            resultPage.setRecords(areaLibraryList);
        }
        return resultPage;
    }

    @Override
    public List<RouteLibraryVO> list(RouteLibrarySearchForm routeLibrarySearchForm) {
        LambdaQueryWrapper<RouteLibrary> queryWrapper = buildLambdaQueryWrapper(routeLibrarySearchForm.getRouteName());
        List<RouteLibrary> scenarioGlobalRoutePlans = list(queryWrapper);
        Map<Long,List<RouteLibraryWayPoint>> routeWayPointMap =  routeLibraryWayPointService.selectMap();
        return convertScenarioRoutePlanVO(scenarioGlobalRoutePlans,routeWayPointMap);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(RouteLibraryAddForm routeLibraryAddForm) {
        validateNameExist(routeLibraryAddForm.getRouteName(),null);
        RouteLibrary routePlan = BeanUtil.toBean(routeLibraryAddForm, RouteLibrary.class);
        save(routePlan);

        List<RouteLibraryWayPoint> routeWayPointList = convertWayPointList(routeLibraryAddForm.getTrackList(),routePlan.getId());
        routeLibraryWayPointService.saveBatch(routeWayPointList);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editRoutePlan(RouteLibraryEditForm routeEditForm) {
        validateNameExist(routeEditForm.getRouteName(),routeEditForm.getId());

        RouteLibrary routePlan = BeanUtil.toBean(routeEditForm, RouteLibrary.class);
        updateById(routePlan);

        List<RouteLibraryWayPoint> routeWayPointList = convertWayPointList(routeEditForm.getTrackList(),routePlan.getId());
        routeLibraryWayPointService.update(routeWayPointList,routeEditForm.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(RouteLibraryDeleteForm routeLibraryDeleteForm) {
        Long id = routeLibraryDeleteForm.getId();
        removeById(id);
        routeLibraryWayPointService.delete(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(RouteLibraryDeleteForm routeLibraryDeleteForm) {
        List<Long> idList = routeLibraryDeleteForm.getIdList();
        if (CollUtils.isEmpty(idList)) {
            throw new ServiceException("请选择要删除的数据");
        }
        removeByIds(idList);
    }

    public List<RouteLibraryWayPoint> convertWayPointList(List<TrackAddForm> trackList, Long routePlanId) {
        if (CollUtil.isEmpty(trackList)) {
            return null;
        }
        List<RouteLibraryWayPoint> result = new ArrayList<>();
        RouteLibraryWayPoint wayPoint;
        int sort = 1;
        for (TrackAddForm trackAddForm : trackList) {
            wayPoint = new RouteLibraryWayPoint();
            result.add(wayPoint);
            wayPoint.setRoutePlanId(routePlanId);
            wayPoint.setRouteEnd(trackAddForm.getEndOfPath());
            wayPoint.setSort(sort++);

            // TODO 缺少入航点与出航点

            wayPoint.setWaypointName(trackAddForm.getWayPointName());
            wayPoint.setLongitude(trackAddForm.getLongitude());
            wayPoint.setLatitude(trackAddForm.getLatitude());

            String height = trackAddForm.getHeight();
            if (StrUtil.isNotBlank(height)) {
                String[] split = StrUtils.splitValidate(height, CommonConstants.SPACE, 2);
                wayPoint.setAltitude(new BigDecimal(split[0]));
                wayPoint.setAltitudeUnit(split[1]);
            }
            wayPoint.setAltitudeReference(trackAddForm.getAltitudeReference());
            wayPoint.setSkip(trackAddForm.getSkip());

            // 速度
            String speed = trackAddForm.getSpeed();
            if (StrUtil.isNotBlank(speed)) {
                String[] split = StrUtils.splitValidate(speed, CommonConstants.SPACE, 2);
                wayPoint.setSpeed(new BigDecimal(split[0]));
                wayPoint.setSpeedUnit(split[1]);
            }

            // 爬升率
            String climbRate = trackAddForm.getClimbRate();
            if (StrUtil.isNotBlank(climbRate)) {
                String[] split = StrUtils.splitValidate(climbRate, CommonConstants.SPACE, 2);
                wayPoint.setClimbRate(new BigDecimal(split[0]));
                wayPoint.setClimbRateUnit(split[1]);
            }

            // 线性加速度
            String linearAcceleration = trackAddForm.getLinearAcceleration();
            if (StrUtil.isNotBlank(linearAcceleration)) {
                String[] split = StrUtils.splitValidate(linearAcceleration, CommonConstants.SPACE, 2);
                wayPoint.setLinearAcceleration(new BigDecimal(split[0]));
                wayPoint.setLinearAccelerationUnit(split[1]);
            }

            // 径向加速度
            String radialAcceleration = trackAddForm.getRadialAcceleration();
            if (StrUtil.isNotBlank(radialAcceleration)) {
                String[] split = StrUtils.splitValidate(linearAcceleration, CommonConstants.SPACE, 2);
                wayPoint.setRadialAcceleration(new BigDecimal(split[0]));
                wayPoint.setRadialAccelerationUnit(split[1]);
            }

            wayPoint.setTurnDirection(trackAddForm.getTurnMode());
            wayPoint.setWaypointMode(trackAddForm.getSwitchOnMode());
        }
        return result;
    }

    public List<RouteLibraryVO> convertScenarioRoutePlanVO(List<RouteLibrary> routePlans, Map<Long,List<RouteLibraryWayPoint>> routeWayPointMap) {
        if (CollUtil.isEmpty(routePlans)) {
            return Collections.emptyList();
        }

        List<RouteLibraryVO> result = new ArrayList<>();

        RouteLibraryVO routeLibraryVO;
        for (RouteLibrary routePlan : routePlans) {
            routeLibraryVO = BeanUtil.toBean(routePlan,RouteLibraryVO.class);
            result.add(routeLibraryVO);

            if (routeWayPointMap.containsKey(routePlan.getId())) {
                List<RouteLibraryWayPointVO> wayPointList = new ArrayList<>();
                RouteLibraryWayPointVO wayPointVO;
                List<RouteLibraryWayPoint> routeWayPointList = routeWayPointMap.get(routePlan.getId());
                for (RouteLibraryWayPoint wayPoint : routeWayPointList) {
                    wayPointVO = new RouteLibraryWayPointVO();
                    wayPointVO.setId(wayPoint.getId());
                    wayPointVO.setAltitudeReference(wayPoint.getAltitudeReference());

                    if (ObjectUtil.isNotNull(wayPoint.getClimbRate())) {
                        wayPointVO.setClimbRate(NumberUtils.processDecimalScaleFive(wayPoint.getClimbRate()) + CommonConstants.SPACE + wayPoint.getClimbRateUnit());
                    }

                    wayPointVO.setDiveRate("0 m/s");
                    wayPointVO.setEndOfPath(wayPoint.getRouteEnd());

                    if (ObjectUtil.isNotNull(wayPoint.getAltitude())) {
                        wayPointVO.setHeight(NumberUtils.processDecimalScaleFive(wayPoint.getAltitude()) + CommonConstants.SPACE + wayPoint.getAltitudeUnit());
                    }

                    wayPointVO.setLatitude(wayPoint.getLatitude());

                    if (ObjectUtil.isNotNull(wayPoint.getLinearAcceleration())) {
                        wayPointVO.setLinearAcceleration(NumberUtils.processDecimalScaleFive(wayPoint.getLinearAcceleration()) + CommonConstants.SPACE + wayPoint.getLinearAccelerationUnit());
                    }

                    wayPointVO.setLongitude(wayPoint.getLongitude());

                    if (ObjectUtil.isNotNull(wayPoint.getRadialAcceleration())) {
                        wayPointVO.setRadialAcceleration(NumberUtils.processDecimalScaleFive(wayPoint.getRadialAcceleration()) + CommonConstants.SPACE + wayPoint.getRadialAccelerationUnit());
                    }

                    wayPointVO.setSkip(wayPoint.getSkip());

                    if (ObjectUtil.isNotNull(wayPoint.getSpeed())) {
                        wayPointVO.setSpeed(NumberUtils.processDecimalScaleFive(wayPoint.getSpeed()) + CommonConstants.SPACE + wayPoint.getSpeedUnit());
                    }
                    wayPointVO.setSwitchOnMode(wayPoint.getWaypointMode());
                    wayPointVO.setWayPointName(wayPoint.getWaypointName());
                    wayPointVO.setTurnMode(wayPoint.getTurnDirection());
                    wayPointList.add(wayPointVO);
                }
                routeLibraryVO.setTrackList(wayPointList);
            }
        }
        return result;
    }

    private LambdaQueryWrapper<RouteLibrary> buildLambdaQueryWrapper(String routeName) {
        return Wrappers.lambdaQuery(RouteLibrary.class)
                .like(StrUtils.isNotBlank(routeName),RouteLibrary::getRouteName, routeName);
    }


    private void validateNameExist(String routeName, Long id) {
        LambdaQueryWrapper<RouteLibrary> queryWrapper = Wrappers.lambdaQuery(RouteLibrary.class)
                .eq(RouteLibrary::getRouteName, routeName)
                .ne(ObjectUtil.isNotNull(id), RouteLibrary::getId, id);
        if (count(queryWrapper) > 0) {
            throw new ServiceException("区域规划路径名称重复");
        }
    }
}
