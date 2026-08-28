package com.vire.code.scenario.scenario.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.DoubleNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.vire.code.scenario.common.entity.model.GlobalConfig;
import com.vire.code.scenario.common.mapper.GlobalConfigMapper;
import com.vire.code.scenario.common.service.IGlobalConfigService;
import com.vire.code.scenario.module.utils.JsonObjectUtil;
import com.vire.code.scenario.scenario.entity.form.ZoneAddByGridReq;
import com.vire.code.scenario.scenario.entity.form.ZoneDeleteReq;
import com.vire.code.scenario.scenario.service.IScenarioService;
import com.vire.code.scenario.scenario.service.IZoneService;
import com.vire.code.scenario.scenario.utils.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.map.LinkedMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.util.StopWatch;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/14 16:16
 */
@Slf4j
@Service
public class ZoneServiceImpl implements IZoneService {

    private static final String ZONE_CATEGORY_CONFIG_TYPE = "ZONE_CATEGORY";
    private static final String DEFAULT_ZONE_CATEGORY = "global";

    @Autowired
    private GlobalConfigMapper globalConfigMapper;
    @Autowired
    private IScenarioService scenarioService;
    @Autowired
    private IGlobalConfigService globalConfigService;
    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public JsonNode getGlobalZoneInfo(String scenarioEditId, Long scenarioId) {
//        return areaPlanService.getGlobalAreaPlan(scenarioEditId);
        String zoneInfo = ScenarioNativeUtil.getInstance().GetGlobalZoneInfo(ScenarioCacheUtil.getNativeId(scenarioEditId));
        JsonNode jsonNode = LibResultUtil.handleObject(zoneInfo, JsonNode.class);
        dealPosition(jsonNode);
        appendZoneCategory(jsonNode, scenarioId);
        return jsonNode;
    }

    private void dealPosition(JsonNode jsonNode) {
        if (jsonNode instanceof ArrayNode) {
            ArrayNode tmp = (ArrayNode) jsonNode;
            for (int i = 0; i < tmp.size(); i++) {
                JsonNode objectNode = tmp.get(i);
                if (objectNode instanceof ObjectNode) {
                    ObjectNode tmpObject = (ObjectNode) objectNode;
                    JsonNode position = objectNode.get("position");
                    if (Objects.nonNull(position)) {
                        JsonNode latitude = position.get("latitude");
                        if (Objects.nonNull(latitude)) {
                            tmpObject.set("position_lat", new DoubleNode(latitude.asDouble()));
                        }
                        JsonNode longitude = position.get("longitude");
                        if (Objects.nonNull(longitude)) {
                            tmpObject.set("position_lon", new DoubleNode(longitude.asDouble()));
                        }
                    }
                }
            }
        }
    }

    @Override
    public JsonNode getLocalZoneInfo(String scenarioEditId, Long scenarioId) {
        String zoneInfo = ScenarioNativeUtil.getInstance().GetLocalZoneInfo(ScenarioCacheUtil.getNativeId(scenarioEditId));
        JsonNode jsonNode = LibResultUtil.handleObject(zoneInfo, JsonNode.class);
        dealPosition(jsonNode);
        appendZoneCategory(jsonNode, scenarioId);
        return jsonNode;
    }

    @Override
    public void addZoneInfo(String scenarioEditId, JsonNode addPara) {
        String zoneInfo = ScenarioNativeUtil.getInstance().AddZone(ScenarioCacheUtil.getNativeId(scenarioEditId), JsonObjectUtil.toJsonString(removeCategoryMetadata(addPara)));
        LibResultUtil.validate(zoneInfo);
        saveZoneCategory(addPara);
    }

    /**
     * 通过网格创建区域
     *
     * @param scenarioEditId
     * @param zoneAddByGridReq
     */
    @Override
    public void addZoneByGrid(String scenarioEditId, ZoneAddByGridReq zoneAddByGridReq) {
        StopWatch stopWatch = new StopWatch();

        stopWatch.start("calculatePoint");
        // 单位m
        Double cellLength = zoneAddByGridReq.getCellLength();
        // 左上角顶点的坐标
        ZoneAddByGridReq.Point leftPoint = zoneAddByGridReq.getLeftPoint();
        Integer xCount = zoneAddByGridReq.getXaxisCount();
        Integer yCount = zoneAddByGridReq.getYaxisCount();
        // 计算出来的区域数
        List<List<Point3D>> lists = EarthPositionCalculateUtil.pointListByGrid(leftPoint.getLongitude(), leftPoint.getLatitude(), cellLength, xCount, yCount);
        ArrayNode dataList = new ObjectMapper().createArrayNode();

        // 循环添加区域
        for (int i = 0; i < lists.size(); i++) {
            List<Point3D> area = lists.get(i);
            ObjectNode node = new ObjectMapper().createObjectNode();
            node.put("maximum_altitude", zoneAddByGridReq.getMaximum_altitude());
            node.put("minimum_altitude", zoneAddByGridReq.getMinimum_altitude());
            node.put("heading", zoneAddByGridReq.getHeading());
            node.put("fill_color", zoneAddByGridReq.getFill_color());
            node.put("line_color", zoneAddByGridReq.getLine_color());
            node.put("zoneType", "polygon");

            node.put("zoneName", zoneAddByGridReq.getZoneNamePrefix() + "_" + (i + 1));
            ArrayNode areaPointList = new ObjectMapper().createArrayNode();
            area.forEach(point -> {
                ObjectNode objectNode = new ObjectMapper().createObjectNode();
                objectNode.put("longitude", point.getX());
                objectNode.put("latitude", point.getY());
                areaPointList.add(objectNode);
            });
            node.set("pointLists", areaPointList);

            dataList.add(node);
        }
        stopWatch.stop();

        stopWatch.start("AddMultiZone");
        String zoneInfo = ScenarioNativeUtil.getInstance().AddMultiZone(ScenarioCacheUtil.getNativeId(scenarioEditId), JsonObjectUtil.toJsonString(dataList));
        LibResultUtil.validate(zoneInfo);
        stopWatch.stop();
        log.info("添加网格, 个数:{}, 耗时:{}", lists.size(), stopWatch.prettyPrint());
    }

    @Override
    public void editZoneInfo(String scenarioEditId, JsonNode editPara) {
        String zoneInfo = ScenarioNativeUtil.getInstance().EditZone(ScenarioCacheUtil.getNativeId(scenarioEditId), JsonObjectUtil.toJsonString(removeCategoryMetadata(editPara)));
        LibResultUtil.validate(zoneInfo);
        saveZoneCategory(editPara);
    }

    @Override
    public void deleteZoneInfo(String scenarioEditId, ZoneDeleteReq deleteZonePara) {
        String zoneInfo = ScenarioNativeUtil.getInstance().DeleteZone(ScenarioCacheUtil.getNativeId(scenarioEditId), deleteZonePara.getPlatformName(), deleteZonePara.getZoneName());
        LibResultUtil.validate(zoneInfo);
        removeZoneCategory(deleteZonePara.getScenarioId(), deleteZonePara.getPlatformName(), deleteZonePara.getZoneName());
    }

    @Override
    public void deleteZoneInfoBatch(String scenarioEditId, List<ZoneDeleteReq> deleteParaBatch) {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        ArrayNode nativeDeleteParams = objectMapper.createArrayNode();
        deleteParaBatch.forEach(zone -> {
            ObjectNode deleteParam = objectMapper.createObjectNode();
            deleteParam.put("platformName", zone.getPlatformName());
            deleteParam.put("zoneName", zone.getZoneName());
            nativeDeleteParams.add(deleteParam);
        });
        String zoneInfo = ScenarioNativeUtil.getInstance().DeleteMultiZone(ScenarioCacheUtil.getNativeId(scenarioEditId), JsonObjectUtil.toJsonString(nativeDeleteParams));
        LibResultUtil.validate(zoneInfo);
        removeZoneCategories(deleteParaBatch);
        stopWatch.stop();
        log.info("删除网格, 个数:{}, 耗时:{} s", deleteParaBatch.size(), stopWatch.getTotalTimeSeconds());
    }

    @Override
    public void addGridInfo(String scenarioEditId, ZoneAddByGridReq zoneAddByGridReq) {
        // 查询配置表网格信息
        Integer count = globalConfigMapper.selectCount(new LambdaQueryWrapper<GlobalConfig>()
                .eq(GlobalConfig::getKey, zoneAddByGridReq.getScenarioId())
                .eq(GlobalConfig::getType, "ZONE_GRID"));
        if (count > 0) {
            return;
        }
        // 左上角顶点的坐标
        ZoneAddByGridReq.Point leftPoint = zoneAddByGridReq.getLeftPoint();

        Map<String, List<List<Point3D>>> map = new LinkedMap<>();

        // 计算出来的区域数，9-13层级经纬度
        List<List<Point3D>> level9 = EarthPositionCalculateUtil.pointListByGridNew(leftPoint.getLongitude(), leftPoint.getLatitude(), 1, 1);
        map.put("9", level9);
        List<List<Point3D>> level10 = EarthPositionCalculateUtil.pointListByGridNew(leftPoint.getLongitude(), leftPoint.getLatitude(), 2, 2);
        map.put("10", level10);
        List<List<Point3D>> level11 = EarthPositionCalculateUtil.pointListByGridNew(leftPoint.getLongitude(), leftPoint.getLatitude(), 4, 4);
        map.put("11", level11);
        List<List<Point3D>> level12 = EarthPositionCalculateUtil.pointListByGridNew(leftPoint.getLongitude(), leftPoint.getLatitude(), 12, 12);
        map.put("12", level12);
        List<List<Point3D>> level13 = EarthPositionCalculateUtil.pointListByGridNew(leftPoint.getLongitude(), leftPoint.getLatitude(), 60, 60);
        map.put("13", level13);

        ArrayNode dataList = new ObjectMapper().createArrayNode();
        for (Map.Entry<String, List<List<Point3D>>> entry : map.entrySet()) {
            List<List<Point3D>> lists = entry.getValue();
            // 循环添加区域
            for (int i = 0; i < lists.size(); i++) {
                List<Point3D> area = lists.get(i);
                ObjectNode node = new ObjectMapper().createObjectNode();
                node.put("maximum_altitude", zoneAddByGridReq.getMaximum_altitude());
                node.put("minimum_altitude", zoneAddByGridReq.getMinimum_altitude());
                node.put("heading", zoneAddByGridReq.getHeading());
                node.put("fill_color", zoneAddByGridReq.getFill_color());
                node.put("line_color", zoneAddByGridReq.getLine_color());
                node.put("zoneType", "polygon");

                node.put("zoneName", zoneAddByGridReq.getZoneNamePrefix() + entry.getKey() + "_" + (i + 1));
                ArrayNode areaPointList = new ObjectMapper().createArrayNode();
                area.forEach(point -> {
                    ObjectNode objectNode = new ObjectMapper().createObjectNode();
                    objectNode.put("longitude", point.getX());
                    objectNode.put("latitude", point.getY());
                    areaPointList.add(objectNode);
                });
                node.set("pointLists", areaPointList);
                dataList.add(node);
            }
        }
        // 调用生成网格接口
        String zoneInfo = ScenarioNativeUtil.getInstance().AddMultiZone(ScenarioCacheUtil.getNativeId(scenarioEditId), JsonObjectUtil.toJsonString(dataList));
        LibResultUtil.validate(zoneInfo);
        // 新增配置网格类型信息
        GlobalConfig globalConfig = new GlobalConfig();
        globalConfig.setKey(String.valueOf(zoneAddByGridReq.getScenarioId()));
        globalConfig.setType("ZONE_GRID");
        globalConfigMapper.insert(globalConfig);
        // 保存想定
        scenarioService.saveToFile(scenarioEditId);
    }

    private void appendZoneCategory(JsonNode zoneList, Long scenarioId) {
        ObjectNode categoryConfig = getZoneCategoryConfig(scenarioId);
        if (!(zoneList instanceof ArrayNode)) {
            return;
        }
        for (JsonNode zone : zoneList) {
            if (zone instanceof ObjectNode) {
                String category = categoryConfig.path(buildZoneKey(zone)).asText(DEFAULT_ZONE_CATEGORY);
                ((ObjectNode) zone).put("zoneCategory", category);
            }
        }
    }

    private void saveZoneCategory(JsonNode zone) {
        Long scenarioId = getLongValue(zone, "scenarioId");
        if (scenarioId == null) {
            return;
        }
        ObjectNode categoryConfig = getZoneCategoryConfig(scenarioId);
        categoryConfig.put(buildZoneKey(zone), zone.path("zoneCategory").asText(DEFAULT_ZONE_CATEGORY));
        globalConfigService.setConfig(String.valueOf(scenarioId), ZONE_CATEGORY_CONFIG_TYPE, categoryConfig.toString());
    }

    private void removeZoneCategory(Long scenarioId, String platformName, String zoneName) {
        if (scenarioId == null) {
            return;
        }
        ObjectNode categoryConfig = getZoneCategoryConfig(scenarioId);
        categoryConfig.remove(buildZoneKey(platformName, zoneName));
        globalConfigService.setConfig(String.valueOf(scenarioId), ZONE_CATEGORY_CONFIG_TYPE, categoryConfig.toString());
    }

    private void removeZoneCategories(List<ZoneDeleteReq> zones) {
        if (zones == null || zones.isEmpty() || zones.get(0).getScenarioId() == null) {
            return;
        }
        Long scenarioId = zones.get(0).getScenarioId();
        ObjectNode categoryConfig = getZoneCategoryConfig(scenarioId);
        zones.forEach(zone -> categoryConfig.remove(buildZoneKey(zone.getPlatformName(), zone.getZoneName())));
        globalConfigService.setConfig(String.valueOf(scenarioId), ZONE_CATEGORY_CONFIG_TYPE, categoryConfig.toString());
    }

    private ObjectNode getZoneCategoryConfig(Long scenarioId) {
        if (scenarioId == null) {
            return objectMapper.createObjectNode();
        }
        String config = globalConfigService.getConfig(String.valueOf(scenarioId), ZONE_CATEGORY_CONFIG_TYPE);
        if (!StringUtils.hasText(config)) {
            return objectMapper.createObjectNode();
        }
        try {
            JsonNode configNode = objectMapper.readTree(config);
            return configNode instanceof ObjectNode ? (ObjectNode) configNode : objectMapper.createObjectNode();
        } catch (Exception e) {
            log.warn("区域分组配置解析失败, scenarioId: {}", scenarioId, e);
            return objectMapper.createObjectNode();
        }
    }

    private JsonNode removeCategoryMetadata(JsonNode zone) {
        JsonNode nativeZone = zone.deepCopy();
        if (nativeZone instanceof ObjectNode) {
            ((ObjectNode) nativeZone).remove("zoneCategory");
            ((ObjectNode) nativeZone).remove("scenarioId");
        }
        return nativeZone;
    }

    private String buildZoneKey(JsonNode zone) {
        String platformName = getTextValue(zone, "platName", "parentPlatform", "owner_platform", "reference_platform", "platformName");
        return buildZoneKey(platformName, zone.path("zoneName").asText());
    }

    private String buildZoneKey(String platformName, String zoneName) {
        return StringUtils.hasText(platformName) ? platformName + "::" + zoneName : zoneName;
    }

    private String getTextValue(JsonNode node, String... fieldNames) {
        for (String fieldName : fieldNames) {
            String value = node.path(fieldName).asText();
            if (StringUtils.hasText(value)) {
                return value;
            }
        }
        return "";
    }

    private Long getLongValue(JsonNode node, String fieldName) {
        JsonNode value = node.get(fieldName);
        return value == null || value.isNull() ? null : value.asLong();
    }
}
