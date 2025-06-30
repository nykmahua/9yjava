package com.vire.code.scenario.scenario.entity.dto;

import lombok.Data;

import java.util.List;

@Data
public class K3SNavigationModelDTO {

    private String id;

    private String navigationGroupName;

    List<K3SNavigationModelNodeDTO> children;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNavigationGroupName() {
        return navigationGroupName;
    }

    public void setNavigationGroupName(String navigationGroupName) {
        this.navigationGroupName = navigationGroupName;
    }

    public List<K3SNavigationModelNodeDTO> getChildren() {
        return children;
    }

    public void setChildren(List<K3SNavigationModelNodeDTO> children) {
        this.children = children;
    }
}
