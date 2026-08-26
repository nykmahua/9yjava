package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.Data;

@Data
public class UpdateJsonInfo {


    private JsonNode jsonInfo;
    private JsonNode addJsonInfo;
    private JsonNode delJsonInfo;
    private Long id;

    private String scenarioEdit;
}
