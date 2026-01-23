/*
 * *************************************************************************
 * *************************************************************************
 * *******************   Copyright (c) 2003 - 2026         *****************
 * *******************      by VIRE Technologies.          *****************
 * *******************       All Rights Reserved           *****************
 * *************************************************************************
 * *************************************************************************
 *
 *  If any question, please write to VIRE Technologies for
 *  more information:
 * 			Techart Plaza, A16, No.30 XueYuan Road,
 * 			Haidian District Beijing 100083,
 * 			P.R. China
 *
 *  For more, please visit company website: www.vire.cn
 * *************************************************************************
 */

package com.vire.code.scenario.core.service.impl;

import com.vire.code.base.utils.XResult;
import com.vire.code.exception.ServiceException;
import com.vire.code.scenario.core.agent.IScenarioAgent;
import com.vire.code.scenario.core.agent.ScenarioAction;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformAddForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformDeleteForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformEditForm;
import com.vire.code.scenario.core.entity.form.scenario.route.ScenarioRouteAddForm;
import com.vire.code.scenario.core.entity.form.scenario.route.ScenarioRouteDeleteForm;
import com.vire.code.scenario.core.entity.form.scenario.route.TrackAddForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatform;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioRoutePlan;
import com.vire.code.scenario.core.feign.PlatformTypeFeign;
import com.vire.code.scenario.core.feign.vo.PlatformTypeVO;
import com.vire.code.scenario.core.geo.IGeoService;
import com.vire.code.scenario.core.geo.Position;
import com.vire.code.scenario.core.service.IScenarioAgentService;
import com.vire.code.scenario.core.service.IScenarioPlatformService;
import com.vire.code.scenario.core.service.IScenarioRoutePlanService;
import com.vire.code.scenario.core.service.IScenarioSimulationParameterConfigService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;

@Slf4j
@Service
public class ScenarioAgentServiceImpl implements IScenarioAgentService {

    @Autowired
    private IScenarioAgent agent;

    @Autowired
    private IGeoService geoService;

    @Autowired
    private IScenarioPlatformService platformService;

    @Autowired
    private IScenarioRoutePlanService routePlanService;

    @Autowired
    private PlatformTypeFeign platformTypeFeign;

    @Resource
    private IScenarioSimulationParameterConfigService simConfigService;

    @Override
    public void generate(Long scenarioId, String prompt) {
        ScenarioAction action = agent.generate(prompt);
        if (action.isAdd()) {
            addPlatforms(scenarioId, action);
            addRoutes(scenarioId, action);
        } else if (action.isDelete()) {
            removePlatforms(scenarioId, action);
            removeRoutes(scenarioId, action);
        } else if (action.isModify()) {
            modifyPlatform(scenarioId, action);
        }
    }

    private void addPlatforms(Long scenarioId, ScenarioAction action) {
        List<ScenarioAction.Entity> entities = action.getEntities();
        if (CollectionUtils.isEmpty(entities)) {
            return;
        }

        Map<String, Long> platformTypeIdMap = getPlatformTypeIdMap();

        Set<String> platformNames = new HashSet<>();
        List<ScenarioPlatform> platforms = platformService.selectListByScenarioId(scenarioId);
        if (CollectionUtils.isNotEmpty(platforms)) {
            platforms.forEach(platform -> platformNames.add(platform.getPlatformName()));
        }

        List<ScenarioAction.Position> positions = action.getPositions();
        Map<String, Position> entityPositionMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(positions)) {
            for (ScenarioAction.Position position : positions) {
                Position p = geoService.queryPositonByName(position.getPosition());
                if (p == null) {
                    continue;
                }
                String entityName = position.getEntityName();
                entityPositionMap.put(entityName, p);
            }
        }

        for (ScenarioAction.Entity entity : entities) {
            String name = entity.getName();
            int count;
            try {
                count = Integer.parseInt(entity.getCount());
            } catch (Exception e) {
                continue;
            }

            for (int i = 0; i < count; i++) {
                String platformName = generateName(platformNames, name);

                ScenarioPlatformAddForm form = new ScenarioPlatformAddForm();
                form.setScenarioId(scenarioId);
                form.setPlatType(name);
                form.setPlatformTypeId(platformTypeIdMap.get(name));
                form.setName(platformName);

                Position position = entityPositionMap.get(name);
                if (position != null) {
                    form.setLatitude(BigDecimal.valueOf(position.getLatitude()));
                    form.setLongitude(BigDecimal.valueOf(position.getLongitude()));
                    platformService.saveScenarioPlatform(form);
                }
            }
        }
    }

    private void addRoutes(Long scenarioId, ScenarioAction action) {
        List<ScenarioAction.Route> routes = action.getRoutes();
        if (CollectionUtils.isEmpty(routes)) {
            return;
        }

        Map<String, Long> platformIdMap = getPlatformIdMap(scenarioId);
        for (ScenarioAction.Route route : routes) {
            String entityName = route.getEntityName();
            Long platformId = platformIdMap.get(entityName);

            // 删除航路
            ScenarioRoutePlan routePlan = routePlanService.getByPlatformIdAndScenarioId(platformId, scenarioId);
            if (routePlan != null) {
                ScenarioRouteDeleteForm form = new ScenarioRouteDeleteForm();
                form.setScenarioId(scenarioId);
                form.setRoutePlanId(routePlan.getId());
                routePlanService.delete(form);
            }

            List<String> waypoints = route.getWaypoints();
            if (CollectionUtils.isEmpty(waypoints)) {
                continue;
            }

            ScenarioRouteAddForm form = new ScenarioRouteAddForm();
            form.setScenarioId(scenarioId);
            form.setPlatformId(platformId);
            form.setRouteName(entityName + "_Route");

            List<TrackAddForm> trackList = new ArrayList<>();
            int i = 0;
            for (String waypoint : waypoints) {
                Position p = geoService.queryPositonByName(waypoint);

                TrackAddForm trackForm = new TrackAddForm();
                trackForm.setLatitude(BigDecimal.valueOf(p.getLatitude()));
                trackForm.setLongitude(BigDecimal.valueOf(p.getLongitude()));
                trackForm.setSpeed("250 km/h");
                trackForm.setHeight("5000 m");
                trackForm.setWayPointName("Waypoint_" + i);
                trackList.add(trackForm);

                i++;
            }

            if (CollectionUtils.isEmpty(trackList)) {
                continue;
            }

            form.setTrackList(trackList);
            routePlanService.saveRoutePlan(form);
        }
    }

    private void removeRoutes(Long scenarioId, ScenarioAction action) {
        String target = action.getTarget();

        Map<String, Long> platformIdMap = getPlatformIdMap(scenarioId);
        Long platformId = platformIdMap.get(target);

        // 删除航路
        ScenarioRoutePlan routePlan = routePlanService.getByPlatformIdAndScenarioId(platformId, scenarioId);
        if (routePlan != null) {
            ScenarioRouteDeleteForm form = new ScenarioRouteDeleteForm();
            form.setScenarioId(scenarioId);
            form.setRoutePlanId(routePlan.getId());
            routePlanService.delete(form);
        }
    }

    private String generateName(Set<String> names, String name) {
        String lName = name;
        for (int i = 1; i < 1_000_000; i++) {
            if (names.contains(lName)) {
                lName = name + "_" + i;
            } else {
                names.add(lName);
                return lName;
            }
        }
        return lName + "_impossible";
    }

    private void removePlatforms(Long scenarioId, ScenarioAction action) {
        String target = action.getTarget();
        Map<String, Long> platformIdMap = getPlatformIdMap(scenarioId);

        ScenarioPlatformDeleteForm form = new ScenarioPlatformDeleteForm();
        form.setScenarioId(scenarioId);
        form.setPlatformId(platformIdMap.get(target));
        platformService.delete(form);
    }

    private Map<String, Long> getPlatformIdMap(Long scenarioId) {
        List<ScenarioPlatform> platforms = platformService.selectListByScenarioId(scenarioId);
        if (CollectionUtils.isEmpty(platforms)) {
            return Collections.emptyMap();
        }

        Map<String, Long> platformIdMap = new HashMap<>();
        for (ScenarioPlatform platform : platforms) {
            platformIdMap.put(platform.getPlatformName(), platform.getId());
        }

        return platformIdMap;
    }

    private Map<String, Long> getPlatformTypeIdMap() {
        List<PlatformTypeVO> platformTypeList = XResult.unwrap(
                () -> platformTypeFeign.getPlatformTypeList(null), "获取平台类型失败");
        if (CollectionUtils.isEmpty(platformTypeList)) {
            return Collections.emptyMap();
        }

        Map<String, Long> platformTypeIdMap = new HashMap<>();
        for (PlatformTypeVO platformType : platformTypeList) {
            platformTypeIdMap.put(platformType.getName(), platformType.getId());
        }

        return platformTypeIdMap;
    }

    private void modifyPlatform(Long scenarioId, ScenarioAction action) {
        String target = action.getTarget();
        if (StringUtils.isBlank(target) || StringUtils.equalsIgnoreCase(target, "N/A")) {
            return;
        }

        Map<String, Long> platformIdMap = getPlatformIdMap(scenarioId);
        Long platformId = platformIdMap.get(target);
        if (platformId == null) {
            throw new ServiceException("平台[" + target + "]不存在");
        }

        // 修改位置
        List<ScenarioAction.Position> positions = action.getPositions();
        if (CollectionUtils.isEmpty(positions)) {
            return;
        }
        Position position = null;
        for (ScenarioAction.Position p : positions) {
            if (target.equals(p.getEntityName())) {
                position = geoService.queryPositonByName(p.getPosition());
                break;
            }
        }
        if (position == null) {
            return;
        }
        ScenarioPlatformEditForm form = new ScenarioPlatformEditForm();
        form.setId(platformId);
        form.setScenarioId(scenarioId);
        form.setLatitude(BigDecimal.valueOf(position.getLatitude()));
        form.setLongitude(BigDecimal.valueOf(position.getLongitude()));
        platformService.update(form);
    }

}
