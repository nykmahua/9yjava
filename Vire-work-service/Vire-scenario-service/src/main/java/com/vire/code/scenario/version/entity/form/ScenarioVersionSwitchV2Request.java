package com.vire.code.scenario.version.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ScenarioVersionSwitchV2Request {

    @ApiModelProperty(value = "想定ID")
    private Long scenarioId;

    @ApiModelProperty(value = "回退版本ID")
    private Long versionId;

    @ApiModelProperty(value = "版本号")
    private String versionNumber;

    @ApiModelProperty(value = "版本描述")
    private String changelog;


}
