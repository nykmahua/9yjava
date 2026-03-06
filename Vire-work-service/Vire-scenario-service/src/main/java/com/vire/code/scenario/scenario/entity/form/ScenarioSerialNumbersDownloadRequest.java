package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ScenarioSerialNumbersDownloadRequest {

    @ApiModelProperty(value = "想定ID列表")
    private List<Long> scenarioIds;

}
