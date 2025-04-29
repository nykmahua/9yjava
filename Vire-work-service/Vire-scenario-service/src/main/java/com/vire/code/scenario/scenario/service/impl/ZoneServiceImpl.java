package com.vire.code.scenario.scenario.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.scenario.module.utils.JsonObjectUtil;
import com.vire.code.scenario.scenario.entity.form.ZoneDeleteReq;
import com.vire.code.scenario.scenario.utils.LibResultUtil;
import com.vire.code.scenario.scenario.service.IZoneService;
import com.vire.code.scenario.scenario.utils.ScenarioCacheUtil;
import com.vire.code.scenario.scenario.utils.ScenarioNativeUtil;
import org.springframework.stereotype.Service;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/14 16:16
 */
@Service
public class ZoneServiceImpl implements IZoneService {
    @Override
    public JsonNode getGlobalZoneInfo(String scenarioEditId) {
        String zoneInfo = ScenarioNativeUtil.getInstance().GetGlobalZoneInfo(ScenarioCacheUtil.getNativeId(scenarioEditId));
        return LibResultUtil.handleObject(zoneInfo, JsonNode.class);
    }

    @Override
    public JsonNode getLocalZoneInfo(String scenarioEditId) {
        String zoneInfo = ScenarioNativeUtil.getInstance().GetLocalZoneInfo(ScenarioCacheUtil.getNativeId(scenarioEditId));
        return LibResultUtil.handleObject(zoneInfo, JsonNode.class);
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
