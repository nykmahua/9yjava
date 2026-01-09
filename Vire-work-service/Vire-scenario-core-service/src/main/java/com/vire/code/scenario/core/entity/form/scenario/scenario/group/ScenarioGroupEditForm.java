package com.vire.code.scenario.core.entity.form.scenario.scenario.group;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class ScenarioGroupEditForm {

    @ApiModelProperty(value = "想定组ID")
    @NotNull(message = "想定组ID不能为空")
    private Long id;

    @ApiModelProperty("想定组名称")
    @NotBlank(message = "想定组名称不能为空")
    private String scenarioGroupName;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("是否案例库")
    @NotBlank(message = "是否案例库不能为空")
    private String isCaseLibrary;
}
