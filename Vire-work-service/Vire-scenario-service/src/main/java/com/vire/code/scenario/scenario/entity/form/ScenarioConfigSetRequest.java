package com.vire.code.scenario.scenario.entity.form;

import com.vire.code.scenario.scenario.entity.dto.ScenarioConfig;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class ScenarioConfigSetRequest {

    @ApiModelProperty(value = "想定编辑ID")
    private String scenarioEditId;

    @ApiModelProperty(value = "想定ID(在想定编辑界面应当使用想定编辑ID)")
    private Long scenarioId;

    @ApiModelProperty(value = "想定配置")
    private ScenarioConfig config;

}
