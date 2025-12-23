package com.vire.code.scenario.core.entity.form.scenario.scenario;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class ScenarioEditForm {

    @ApiModelProperty(value = "ID")
    @NotNull(message = "ID不能为空")
    private Long id;

    /**
     * 所属组ID
     */
    @ApiModelProperty("所属组ID")
    @NotNull(message = "所属组不能为空")
    private Long groupId;

    /**
     * 想定名称
     */
    @ApiModelProperty("想定名称")
    @NotNull(message = "想定名称不能为空")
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
