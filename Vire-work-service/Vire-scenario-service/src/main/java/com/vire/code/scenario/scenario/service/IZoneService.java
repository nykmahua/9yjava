package com.vire.code.scenario.scenario.service;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/14 16:15
 */
public interface IZoneService {
    /**
     * 获取全局区域信息
     */
    JsonNode getGlobalZoneInfo(String scenarioEditId);

    /**
     * 获取所有平台区域信息
     */
    JsonNode getLocalZoneInfo(String scenarioEditId);
}
