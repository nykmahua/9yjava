package com.vire.code.scenario.core.entity.form.scenario.scenario;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ScenarioSearchForm {

    @ApiModelProperty(value = "是否案例")
    private Integer isCase;

    @ApiModelProperty(value = "分组ID")
    private Long groupId;
}
