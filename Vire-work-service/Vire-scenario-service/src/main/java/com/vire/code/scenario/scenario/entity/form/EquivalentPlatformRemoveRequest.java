package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class EquivalentPlatformRemoveRequest {
    @ApiModelProperty(value = "想定编辑ID", required = true)
    private String scenarioEditId;
}
