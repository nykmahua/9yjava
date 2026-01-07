package com.vire.code.scenario.core.entity.form.scenario.platform;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ScenarioPlatformComponentParamAddForm {

    @ApiModelProperty(value = "想定ID")
    private Long scenarioId;

    @ApiModelProperty("平台ID")
    private Long platformId;

    @ApiModelProperty(value = "组件ID")
    private Long componentId;

    @ApiModelProperty("字段名称")
    private String name;

    @ApiModelProperty("值")
    private String value;

    @ApiModelProperty("单位")
    private String unit;
}
