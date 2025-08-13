package com.vire.code.scenario.version.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ScenarioVersionCreateRequest {

    @ApiModelProperty(value = "版本号")
    private String versionNumber;

    @ApiModelProperty(value = "更新日志")
    private String changelog;

}
