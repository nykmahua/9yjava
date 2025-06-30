package com.vire.code.scenario.module.entity.dto;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class NavigationAnalysisDTO {

    private String nodeId;

    private Map<String, String> navMap = new HashMap<>();

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public Map<String, String> getNavMap() {
        return navMap;
    }

    public void setNavMap(Map<String, String> navMap) {
        this.navMap = navMap;
    }
}
