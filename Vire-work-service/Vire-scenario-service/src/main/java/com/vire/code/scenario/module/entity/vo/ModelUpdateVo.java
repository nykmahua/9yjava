package com.vire.code.scenario.module.entity.vo;

import lombok.Data;

@Data
public class ModelUpdateVo {

    private String id;

    private String behaviorGroupName;

    private String behaviorName;

    private String navigationGroupName;

    private String navigationName;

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

    public String getBehaviorName() {
        return behaviorName;
    }

    public void setBehaviorName(String behaviorName) {
        this.behaviorName = behaviorName;
    }

    public String getNavigationGroupName() {
        return navigationGroupName;
    }

    public void setNavigationGroupName(String navigationGroupName) {
        this.navigationGroupName = navigationGroupName;
    }

    public String getNavigationName() {
        return navigationName;
    }

    public void setNavigationName(String navigationName) {
        this.navigationName = navigationName;
    }
}
