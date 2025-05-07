package com.vire.code.scenario.scenario.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.DoubleNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.vire.code.scenario.module.utils.JsonObjectUtil;
import com.vire.code.scenario.scenario.entity.form.ZoneDeleteReq;
import com.vire.code.scenario.scenario.utils.LibResultUtil;
import com.vire.code.scenario.scenario.service.IZoneService;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/14 16:16
 */
@Service
public class ZoneServiceImpl implements IZoneService {
    @Override
    public JsonNode getGlobalZoneInfo(String scenarioEditId) {
        String zoneInfo = ScenarioNativeUtil.getInstance().GetGlobalZoneInfo(ScenarioCacheUtil.getNativeId(scenarioEditId));
        JsonNode jsonNode = LibResultUtil.handleObject(zoneInfo, JsonNode.class);
        dealPosition(jsonNode);
        return jsonNode;
    }

    private void dealPosition(JsonNode jsonNode) {
        if (jsonNode instanceof ArrayNode) {
            ArrayNode tmp = (ArrayNode) jsonNode;
            for (int i = 0; i< tmp.size(); i++) {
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
        String zoneInfo = ScenarioNativeUtil.getInstance().AddZone(ScenarioCacheUtil.getNativeId(scenarioEditId), JsonObjectUtil.toJsonString(addPara));
        LibResultUtil.validate(zoneInfo);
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
}
