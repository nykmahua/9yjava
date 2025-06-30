package com.vire.code.scenario.module.entity.dto;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class BehaviorAnalysisDTO {

    private String nodeId;

    private Map<String, String> behMap = new HashMap<>();

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public Map<String, String> getBehMap() {
        return behMap;
    }

    public void setBehMap(Map<String, String> behMap) {
        this.behMap = behMap;
    }
}
