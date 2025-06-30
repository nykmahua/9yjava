package com.vire.code.scenario.module.entity.dto;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class NavigationModelDTO {

    private String navTxtJson;

    private Map<String, String> txtJsonMap = new HashMap<>();

    private Boolean flag;

    public String getNavTxtJson() {
        return navTxtJson;
    }

    public void setNavTxtJson(String navTxtJson) {
        this.navTxtJson = navTxtJson;
    }

    public Map<String, String> getTxtJsonMap() {
        return txtJsonMap;
    }

    public void setTxtJsonMap(Map<String, String> txtJsonMap) {
        this.txtJsonMap = txtJsonMap;
    }

    public Boolean getFlag() {
        return flag;
    }

    public void setFlag(Boolean flag) {
        this.flag = flag;
    }
}
