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
import com.vire.code.scenario.core.agent.IScenarioAgent;
import com.vire.code.scenario.core.agent.ScenarioAction;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformAddForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformDeleteForm;
import com.vire.code.scenario.core.entity.form.scenario.platform.ScenarioPlatformEditForm;
import com.vire.code.scenario.core.entity.form.scenario.route.ScenarioRouteAddForm;
import com.vire.code.scenario.core.entity.form.scenario.route.ScenarioRouteDeleteForm;
import com.vire.code.scenario.core.entity.form.scenario.route.TrackAddForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.SimulationEventItemAddForm;
import com.vire.code.scenario.core.entity.form.scenario.scenario.SimulationGeneralAddForm;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioPlatform;
import com.vire.code.scenario.core.entity.model.scenario.ScenarioRoutePlan;
import com.vire.code.scenario.core.feign.PlatformTypeFeign;
import com.vire.code.scenario.core.feign.vo.PlatformTypeVO;
import com.vire.code.scenario.core.geo.IGeoService;
import com.vire.code.scenario.core.geo.Position;
import com.vire.code.scenario.core.service.*;
import com.vire.code.scenario.core.utils.cache.ScenarioCache;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Resource
    private IScenarioPlatformComponentService platformComponentService;

    @Resource
    private ScenarioCache scenarioCache;

    @Data
    public static class Context {

        private Long scenarioId;

        ScenarioAction action;

        Map<String, Long> platformIdMap;

        Map<String, Long> platformTypeIdMap;

        Set<String> platformNames = new HashSet<>();

        public Long getPlatformId(String name) {
            if (MapUtils.isEmpty(platformTypeIdMap)) {
                platformTypeIdMap = new HashMap<>();
            }
            return platformIdMap.get(name);
        }

        public Long getPlatformTypeId(String name) {
            if (MapUtils.isEmpty(platformTypeIdMap)) {
                platformTypeIdMap = new HashMap<>();
            }
            return platformTypeIdMap.get(name);
        }

        public void addPlatform(Long id, String name) {
            if (MapUtils.isEmpty(platformIdMap)) {
                platformIdMap = new HashMap<>();
            }
            platformIdMap.put(name, id);
            platformNames.add(name);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void generate(Long scenarioId, String prompt) {
        ScenarioAction action = agent.generate(prompt);

        Map<String, Long> platformIdMap = getPlatformIdMap(scenarioId);
        Map<String, Long> platformTypeMap = getPlatformTypeIdMap();

        Set<String> platformNames = new HashSet<>();
        List<ScenarioPlatform> platforms = platformService.selectListByScenarioId(scenarioId);
        if (CollectionUtils.isNotEmpty(platforms)) {
            platforms.forEach(platform -> platformNames.add(platform.getPlatformName()));
        }

        Context context = new Context();
        context.setAction(action);
        context.setScenarioId(scenarioId);
        context.setPlatformNames(platformNames);
        context.setPlatformIdMap(platformIdMap);
        context.setPlatformTypeIdMap(platformTypeMap);

        handlePlatforms(context, action.getEntities());
        handleSimulationConfig(context, action.getSimulation());
    }

    private void handlePlatforms(Context context, List<ScenarioAction.Entity> entities) {
        if (entities == null || entities.isEmpty()) return;

        for (ScenarioAction.Entity entity : entities) {
            if (entity.isAdd()) {
                addPlatform(context, entity);
            } else if (entity.isModify()) {
                modifyPlatform(context, entity);
            } else if (entity.isRemove()) {
                removePlatform(context, entity);
            }
        }
    }

    private void addPlatform(Context ctx, ScenarioAction.Entity entity) {
        Long scenarioId = ctx.getScenarioId();

        String name = entity.getName();
        String type = entity.getType();
        String positionName = entity.getPosition();

        String platformName = generateName(ctx.getPlatformNames(), name);
        Long platformTypeId = ctx.getPlatformTypeId(name);
        if (platformTypeId == null) {
            type = "WSF_PLATFORM";
        }

        ScenarioPlatformAddForm form = new ScenarioPlatformAddForm();
        form.setScenarioId(ctx.getScenarioId());
        form.setPlatType(type);
        form.setPlatformTypeId(platformTypeId);
        form.setName(platformName);

        Position position = geoService.queryPositonByName(positionName);
        if (position != null) {
            form.setLatitude(BigDecimal.valueOf(position.getLatitude()));
            form.setLongitude(BigDecimal.valueOf(position.getLongitude()));

            Long id = platformService.saveScenarioPlatform(form);
            ctx.addPlatform(id, platformName);
            entity.setName(platformName);

            if (platformTypeId == null) {
                Long versionId = scenarioCache.getCurrentVersionId(scenarioId);
                platformComponentService.createDefaultMover(Collections.singletonList(id), scenarioId, versionId);
            }
        }

        // 处理行动策略
        handleRoute(ctx, entity, entity.getRoute());
        // 处理行动策略
        handleStrategies(ctx, entity, entity.getStrategies());
    }

    private void modifyPlatform(Context ctx, ScenarioAction.Entity entity) {
        String name = entity.getName();

        // 修改位置
        String positionName = entity.getPosition();
        if (isValid(positionName)) {
            Position position = geoService.queryPositonByName(positionName);

            ScenarioPlatformEditForm form = new ScenarioPlatformEditForm();
            form.setId(ctx.getPlatformId(name));
            form.setScenarioId(ctx.getScenarioId());
            form.setLatitude(BigDecimal.valueOf(position.getLatitude()));
            form.setLongitude(BigDecimal.valueOf(position.getLongitude()));

            platformService.update(form);
        }

        // 修改类型
        String type = entity.getType();
        if (isValid(type)) {
            // TODO:修改类型
        }

        // 处理行动策略
        handleRoute(ctx, entity, entity.getRoute());
        // 处理行动策略
        handleStrategies(ctx, entity, entity.getStrategies());
    }

    public boolean isValid(String string) {
        return StringUtils.isNotBlank(string) && !StringUtils.equalsIgnoreCase(string, "n/a");
    }

    private void removePlatform(Context ctx, ScenarioAction.Entity entity) {
        ScenarioPlatformDeleteForm form = new ScenarioPlatformDeleteForm();
        form.setScenarioId(ctx.getScenarioId());
        form.setPlatformId(ctx.getPlatformId(entity.getName()));
        platformService.delete(form);
    }

    private void handleRoute(Context ctx, ScenarioAction.Entity entity, ScenarioAction.Route route) {
        if (entity == null || route == null) return;

        if (route.isAdd()) {
            addRoute(ctx, entity, route);
        } else if (route.isModify()) {
            modifyRoute(ctx, entity, route);
        } else if (route.isRemove()) {
            removeRoute(ctx, entity, route);
        }
    }

    private void addRoute(Context ctx, ScenarioAction.Entity entity, ScenarioAction.Route route) {
        String entityName = entity.getName();
        removeRoute(ctx, entity, route);

        ScenarioRouteAddForm form = new ScenarioRouteAddForm();
        form.setScenarioId(ctx.getScenarioId());
        form.setPlatformId(ctx.getPlatformId(entityName));
        form.setRouteName(entityName + "_Route");

        List<String> points = route.getPoints();
        if (CollectionUtils.isEmpty(points) || points.size() < 2) {
            return;
        }

        List<TrackAddForm> trackList = new ArrayList<>();
        int i = 0;
        for (String point : points) {
            Position p = geoService.queryPositonByName(point);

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
            return;
        }

        form.setTrackList(trackList);
        routePlanService.saveRoutePlan(form);
    }

    private void modifyRoute(Context ctx, ScenarioAction.Entity entity, ScenarioAction.Route route) {
        removeRoute(ctx, entity, route);
        addRoute(ctx, entity, route);
    }

    private void removeRoute(Context ctx, ScenarioAction.Entity entity, ScenarioAction.Route route) {
        Long scenarioId = ctx.getScenarioId();
        String entityName = entity.getName();
        ScenarioRoutePlan routePlan = routePlanService.getByPlatformIdAndScenarioId(ctx.getPlatformId(entityName), scenarioId);
        if (routePlan != null) {
            ScenarioRouteDeleteForm form = new ScenarioRouteDeleteForm();
            form.setScenarioId(scenarioId);
            form.setRoutePlanId(routePlan.getId());
            routePlanService.delete(form);
        }
    }

    private void handleStrategies(Context ctx, ScenarioAction.Entity entity, List<ScenarioAction.Strategy> strategies) {
        if (entity == null || strategies == null || strategies.isEmpty()) return;

        for (ScenarioAction.Strategy strategy : strategies) {
            if (strategy.isAdd()) {
                addStrategy(ctx, entity, strategy);
            } else if (strategy.isModify()) {
                modifyStrategy(ctx, entity, strategy);
            } else if (strategy.isRemove()) {
                removeStrategy(ctx, entity, strategy);
            }
        }
    }

    private void addStrategy(Context ctx, ScenarioAction.Entity entity, ScenarioAction.Strategy strategy) {

    }

    private void modifyStrategy(Context ctx, ScenarioAction.Entity entity, ScenarioAction.Strategy strategy) {

    }

    private void removeStrategy(Context ctx, ScenarioAction.Entity entity, ScenarioAction.Strategy strategy) {

    }

    private void handleSimulationConfig(Context ctx, ScenarioAction.Simulation simulation) {
        Long scenarioId = ctx.getScenarioId();

        String duration = simulation.getDuration();
        boolean recordReplay = isTrue(simulation.getRecordReplay());
        boolean collectEvents = isTrue(simulation.getCollectEvents());

        // 仿真时长
        SimulationGeneralAddForm generalAddForm = new SimulationGeneralAddForm();
        generalAddForm.setScenarioId(scenarioId);
        if (isValid(duration)) {
            List<SimulationGeneralAddForm.Event> params = new ArrayList<>();
            SimulationGeneralAddForm.Event durationEvent = new SimulationGeneralAddForm.Event();
            durationEvent.setName("endTime");
            durationEvent.setValue(duration);
            params.add(durationEvent);
            generalAddForm.setParamList(params);
            simConfigService.updateGeneralSetting(generalAddForm);
        }

        // 处理事件
        SimulationEventItemAddForm itemAddForm = new SimulationEventItemAddForm();
        itemAddForm.setFilePath("startup.txt");
        itemAddForm.setScenarioId(scenarioId);
        SimulationEventItemAddForm.Event collectEvent = new SimulationEventItemAddForm.Event();
        SimulationEventItemAddForm.Event removeEvent = new SimulationEventItemAddForm.Event();
        removeEvent.setAdd(false);
        if (collectEvents) {
            collectEvent.setName("enable");
            removeEvent.setName("disable");
        } else {
            collectEvent.setName("disable");
            removeEvent.setName("enable");
        }
        collectEvent.setValue("all");
        itemAddForm.setParaList(Arrays.asList(collectEvent, removeEvent));
        simConfigService.save(itemAddForm);
    }

    private boolean isTrue(String value) {
        return StringUtils.isNotBlank(value) && StringUtils.equalsIgnoreCase(value, "true");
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
        List<PlatformTypeVO> platformTypeList = XResult.unwrap(() -> platformTypeFeign.getPlatformTypeList(null), "获取平台类型失败");
        if (CollectionUtils.isEmpty(platformTypeList)) {
            return Collections.emptyMap();
        }

        Map<String, Long> platformTypeIdMap = new HashMap<>();
        for (PlatformTypeVO platformType : platformTypeList) {
            platformTypeIdMap.put(platformType.getName(), platformType.getId());
        }

        return platformTypeIdMap;
    }

}
