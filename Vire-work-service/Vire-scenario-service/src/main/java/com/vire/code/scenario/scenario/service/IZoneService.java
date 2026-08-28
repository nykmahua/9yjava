package com.vire.code.scenario.scenario.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.vire.code.scenario.scenario.entity.form.ZoneAddByGridReq;
import com.vire.code.scenario.scenario.entity.form.ZoneDeleteReq;

import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/14 16:15
 */
public interface IZoneService {
    /**
     * 获取全局区域信息
     */
    JsonNode getGlobalZoneInfo(String scenarioEditId, Long scenarioId);

    /**
     * 获取所有平台区域信息
     */
    JsonNode getLocalZoneInfo(String scenarioEditId, Long scenarioId);

    /**
     * 添加区域
     * @param scenarioEditId
     * @param addPara 添加区域的参数
     */
    void addZoneInfo(String scenarioEditId, JsonNode addPara);

    void addZoneByGrid(String scenarioEditId, ZoneAddByGridReq zoneAddByGridReq);

    /**
     * 编辑区域
     * @param scenarioEditId
     * @param editPara 编辑的区域参数，提供必要的参数，如zoneName, reference_platform
     */
    void editZoneInfo(String scenarioEditId, JsonNode editPara);

    /**
     * 删除区域
     * @param scenarioEditId
     * @param deletePara 删除区域参数，提供必要的参数，如zoneName, reference_platform
     */
    void deleteZoneInfo(String scenarioEditId, ZoneDeleteReq deletePara);

    void deleteZoneInfoBatch(String scenarioEditId, List<ZoneDeleteReq> deleteParaBatch);

    void addGridInfo(String scenarioEditId, ZoneAddByGridReq addByGridReq);
}
