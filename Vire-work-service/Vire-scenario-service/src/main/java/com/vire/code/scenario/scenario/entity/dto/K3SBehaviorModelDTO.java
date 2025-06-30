package com.vire.code.scenario.scenario.entity.dto;

import lombok.Data;

import java.util.List;

@Data
public class K3SBehaviorModelDTO {

    private String id;

    private String behaviorGroupName;

    List<K3SBehaviorModelNodeDTO> children;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBehaviorGroupName() {
        return behaviorGroupName;
    }

    public void setBehaviorGroupName(String behaviorGroupName) {
        this.behaviorGroupName = behaviorGroupName;
    }

    public List<K3SBehaviorModelNodeDTO> getChildren() {
        return children;
    }

    public void setChildren(List<K3SBehaviorModelNodeDTO> children) {
        this.children = children;
    }
}
