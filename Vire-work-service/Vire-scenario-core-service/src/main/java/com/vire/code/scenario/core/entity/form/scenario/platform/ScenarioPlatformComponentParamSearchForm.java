package com.vire.code.scenario.core.entity.form.scenario.platform;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ScenarioPlatformComponentParamSearchForm {

    @ApiModelProperty(value = "想定ID")
    private Long scenarioId;

    @ApiModelProperty(value = "平台ID")
    private Long platformId;

    @ApiModelProperty(value = "组件ID")
    private Long componentId;
}
