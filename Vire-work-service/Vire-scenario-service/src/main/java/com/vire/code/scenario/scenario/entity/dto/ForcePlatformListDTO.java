package com.vire.code.scenario.scenario.entity.dto;

import lombok.Data;

@Data
public class ForcePlatformListDTO {

    private String scenarioEditId;

    private String scenarioId;

    private LcForceProgrammingListDTO result;

    public String getScenarioEditId() {
        return scenarioEditId;
    }

    public void setScenarioEditId(String scenarioEditId) {
        this.scenarioEditId = scenarioEditId;
    }

    public LcForceProgrammingListDTO getResult() {
        return result;
    }

    public void setResult(LcForceProgrammingListDTO result) {
        this.result = result;
    }
}
