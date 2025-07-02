package com.vire.code.scenario.scenario.entity.dto;

import lombok.Data;

import java.util.Map;

@Data
public class K3SBehaviorModelNodeDTO {

    private String nodeId;

    private String behaviorName;

    private String parentId;

    private String fileJson;

    private String behaviorJson;

    private String behaviorDesc;

    private Map<String, String> behaviorKey;

    public String getNodeId() {
        return nodeId;
    }

    public void setNodeId(String nodeId) {
        this.nodeId = nodeId;
    }

    public String getBehaviorName() {
        return behaviorName;
    }

    public void setBehaviorName(String behaviorName) {
        this.behaviorName = behaviorName;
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

    public String getBehaviorJson() {
        return behaviorJson;
    }

    public void setBehaviorJson(String behaviorJson) {
        this.behaviorJson = behaviorJson;
    }

    public Map<String, String> getBehaviorKey() {
        return behaviorKey;
    }

    public void setBehaviorKey(Map<String, String> behaviorKey) {
        this.behaviorKey = behaviorKey;
    }

    public String getBehaviorDesc() {
        return behaviorDesc;
    }

    public void setBehaviorDesc(String behaviorDesc) {
        this.behaviorDesc = behaviorDesc;
    }
}
