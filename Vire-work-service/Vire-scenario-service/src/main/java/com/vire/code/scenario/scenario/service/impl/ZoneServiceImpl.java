package com.vire.code.scenario.scenario.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.DoubleNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.vire.code.scenario.common.entity.model.GlobalConfig;
import com.vire.code.scenario.common.mapper.GlobalConfigMapper;
import com.vire.code.scenario.module.utils.JsonObjectUtil;
import com.vire.code.scenario.scenario.entity.form.ZoneAddByGridReq;
import com.vire.code.scenario.scenario.entity.form.ZoneDeleteReq;
import com.vire.code.scenario.scenario.service.IAreaPlanService;
import com.vire.code.scenario.scenario.service.IScenarioService;
import com.vire.code.scenario.scenario.utils.EarthPositionCalculateUtil;
import com.vire.code.scenario.scenario.utils.LibResultUtil;
import com.vire.code.scenario.scenario.service.IZoneService;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import javafx.geometry.Point3D;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.map.LinkedMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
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

    @Autowired
    private GlobalConfigMapper globalConfigMapper;
    @Autowired
    private IScenarioService scenarioService;

    @Autowired
    private IAreaPlanService areaPlanService;

    @Override
    public JsonNode getGlobalZoneInfo(String scenarioEditId) {
//        return areaPlanService.getGlobalAreaPlan(scenarioEditId);
        String zoneInfo = ScenarioNativeUtil.getInstance().GetGlobalZoneInfo(ScenarioCacheUtil.getNativeId(scenarioEditId));
        JsonNode jsonNode = LibResultUtil.handleObject(zoneInfo, JsonNode.class);
        dealPosition(jsonNode);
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
    public JsonNode getLocalZoneInfo(String scenarioEditId) {
        String zoneInfo = ScenarioNativeUtil.getInstance().GetLocalZoneInfo(ScenarioCacheUtil.getNativeId(scenarioEditId));
        JsonNode jsonNode = LibResultUtil.handleObject(zoneInfo, JsonNode.class);
        dealPosition(jsonNode);
        return jsonNode;
    }

    @Override
    public void addZoneInfo(String scenarioEditId, JsonNode addPara) {
        areaPlanService.saveAreaPlan(scenarioEditId,addPara);

        String zoneInfo = ScenarioNativeUtil.getInstance().AddZone(ScenarioCacheUtil.getNativeId(scenarioEditId), JsonObjectUtil.toJsonString(addPara));
        LibResultUtil.validate(zoneInfo);
    }

    /**
     * 通过网格创建区域
     *
     * @param scenarioEditId
     * @param zoneAddByGridReq
     */
    @Override
    public void addZoneByGrid(String scenarioEditId, ZoneAddByGridReq zoneAddByGridReq) {
        areaPlanService.saveAreaPlanGrid(scenarioEditId,zoneAddByGridReq);
//        StopWatch stopWatch = new StopWatch();
//
//        stopWatch.start("calculatePoint");
//        // 单位m
//        Double cellLength = zoneAddByGridReq.getCellLength();
//        // 左上角顶点的坐标
//        ZoneAddByGridReq.Point leftPoint = zoneAddByGridReq.getLeftPoint();
//        Integer xCount = zoneAddByGridReq.getXaxisCount();
//        Integer yCount = zoneAddByGridReq.getYaxisCount();
//        // 计算出来的区域数
//        List<List<Point3D>> lists = EarthPositionCalculateUtil.pointListByGrid(leftPoint.getLongitude(), leftPoint.getLatitude(), cellLength, xCount, yCount);
//        ArrayNode dataList = new ObjectMapper().createArrayNode();
//
//        // 循环添加区域
//        for (int i = 0; i < lists.size(); i++) {
//            List<Point3D> area = lists.get(i);
//            ObjectNode node = new ObjectMapper().createObjectNode();
//            node.put("maximum_altitude", zoneAddByGridReq.getMaximum_altitude());
//            node.put("minimum_altitude", zoneAddByGridReq.getMinimum_altitude());
//            node.put("heading", zoneAddByGridReq.getHeading());
//            node.put("fill_color", zoneAddByGridReq.getFill_color());
//            node.put("line_color", zoneAddByGridReq.getLine_color());
//            node.put("zoneType", "polygon");
//
//            node.put("zoneName", zoneAddByGridReq.getZoneNamePrefix() + "_" + (i + 1));
//            ArrayNode areaPointList = new ObjectMapper().createArrayNode();
//            area.forEach(point -> {
//                ObjectNode objectNode = new ObjectMapper().createObjectNode();
//                objectNode.put("longitude", point.getX());
//                objectNode.put("latitude", point.getY());
//                areaPointList.add(objectNode);
//            });
//            node.set("pointLists", areaPointList);
//
//            dataList.add(node);
//        }
//        stopWatch.stop();
//
//        stopWatch.start("AddMultiZone");
//        String zoneInfo = ScenarioNativeUtil.getInstance().AddMultiZone(ScenarioCacheUtil.getNativeId(scenarioEditId), JsonObjectUtil.toJsonString(dataList));
//        LibResultUtil.validate(zoneInfo);
//        stopWatch.stop();
//        log.info("添加网格, 个数:{}, 耗时:{}", lists.size(), stopWatch.prettyPrint());
    }

    @Override
    public void editZoneInfo(String scenarioEditId, JsonNode editPara) {
        String zoneInfo = ScenarioNativeUtil.getInstance().EditZone(ScenarioCacheUtil.getNativeId(scenarioEditId), JsonObjectUtil.toJsonString(editPara));
        LibResultUtil.validate(zoneInfo);
    }

    @Override
    public void deleteZoneInfo(String scenarioEditId, ZoneDeleteReq deleteZonePara) {
        String zoneInfo = ScenarioNativeUtil.getInstance().DeleteZone(ScenarioCacheUtil.getNativeId(scenarioEditId), deleteZonePara.getPlatformName(), deleteZonePara.getZoneName());
        LibResultUtil.validate(zoneInfo);
    }

    @Override
    public void deleteZoneInfoBatch(String scenarioEditId, List<ZoneDeleteReq> deleteParaBatch) {
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        String zoneInfo = ScenarioNativeUtil.getInstance().DeleteMultiZone(ScenarioCacheUtil.getNativeId(scenarioEditId), JsonObjectUtil.toJsonString(deleteParaBatch));
        LibResultUtil.validate(zoneInfo);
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
}
