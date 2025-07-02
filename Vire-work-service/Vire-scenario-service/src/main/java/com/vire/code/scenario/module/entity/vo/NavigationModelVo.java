package com.vire.code.scenario.module.entity.vo;

import lombok.Data;

@Data
public class NavigationModelVo {

    private String navigationName;

    private String parentId;

    private String navigationDesc;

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

    public String getNavigationDesc() {
        return navigationDesc;
    }

    public void setNavigationDesc(String navigationDesc) {
        this.navigationDesc = navigationDesc;
    }
}
