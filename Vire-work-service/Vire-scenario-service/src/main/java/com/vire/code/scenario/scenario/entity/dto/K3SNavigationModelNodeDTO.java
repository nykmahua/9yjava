package com.vire.code.scenario.scenario.entity.dto;

import lombok.Data;

import java.util.Map;

@Data
public class K3SNavigationModelNodeDTO {

    private String nodeId;

    private String navigationName;

    private String parentId;

    private String fileJson;

    private String navigationJson;

    private String navigationDesc;

    private Map<String, String> navigationKey;

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public String getNavigationName() {
        return navigationName;
    }

    public void setNavigationName(String navigationName) {
        this.navigationName = navigationName;
    }

    public String getParentId() {
        return parentId;
    }

    public void setParentId(String parentId) {
        this.parentId = parentId;
    }

    public String getFileJson() {
        return fileJson;
    }

    public void setFileJson(String fileJson) {
        this.fileJson = fileJson;
    }

    public String getNavigationJson() {
        return navigationJson;
    }

    public void setNavigationJson(String navigationJson) {
        this.navigationJson = navigationJson;
    }

    public Map<String, String> getNavigationKey() {
        return navigationKey;
    }

    public void setNavigationKey(Map<String, String> navigationKey) {
        this.navigationKey = navigationKey;
    }

    public String getNavigationDesc() {
        return navigationDesc;
    }

    public void setNavigationDesc(String navigationDesc) {
        this.navigationDesc = navigationDesc;
    }
}
