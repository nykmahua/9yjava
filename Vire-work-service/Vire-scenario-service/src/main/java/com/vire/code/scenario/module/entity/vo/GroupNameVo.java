package com.vire.code.scenario.module.entity.vo;

import lombok.Data;

@Data
public class GroupNameVo {

    private String behaviorGroupName;

    private String navigationGroupName;

    public String getBehaviorGroupName() {
        return behaviorGroupName;
    }

    public void setBehaviorGroupName(String behaviorGroupName) {
        this.behaviorGroupName = behaviorGroupName;
    }

    public String getNavigationGroupName() {
        return navigationGroupName;
    }

    public void setNavigationGroupName(String navigationGroupName) {
        this.navigationGroupName = navigationGroupName;
    }
}
