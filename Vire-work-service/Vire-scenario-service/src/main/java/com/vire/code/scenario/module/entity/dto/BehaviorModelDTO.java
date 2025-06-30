package com.vire.code.scenario.module.entity.dto;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

@Data
public class BehaviorModelDTO {

    private String behTxtJson;

    private Map<String, String> txtJsonMap = new HashMap<>();

    private Boolean flag;

    public String getBehTxtJson() {
        return behTxtJson;
    }

    public void setBehTxtJson(String behTxtJson) {
        this.behTxtJson = behTxtJson;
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
