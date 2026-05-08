package com.vire.code.scenario.version.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ScenarioVersionSwitchRequest {

    @ApiModelProperty(value = "版本ID")
    private long versionId;


}
