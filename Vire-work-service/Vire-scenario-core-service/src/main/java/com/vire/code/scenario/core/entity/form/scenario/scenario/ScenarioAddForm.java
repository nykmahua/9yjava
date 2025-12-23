package com.vire.code.scenario.core.entity.form.scenario.scenario;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ScenarioAddForm {

    /**
     * 所属组ID
     */
    @ApiModelProperty("所属组ID")
    private Long groupId;

    /**
     * 想定名称
     */
    @ApiModelProperty("想定名称")
    private String scenarioName;

    /**
     * 想定描述
     */
    @ApiModelProperty("想定描述")
    private String description;

    /**
     * 1 案例, 0场景
     */
    @ApiModelProperty("1 案例, 0场景")
    private Integer isCase;
}
