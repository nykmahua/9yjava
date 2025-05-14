package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@ApiModel(value = "更新任务时间")
@Data
public class TaskReAssignForm {

    @ApiModelProperty(value = "平台名称")
    @NotBlank(message = "平台名称不能为空")
    private String platformName;

    @ApiModelProperty(value = "行为树名称", required = true)
    @NotBlank(message = "行为树名称不能为空")
    private String behaviorTreeName;

    @ApiModelProperty(value = "开机时间", required = true)
    @NotNull(message = "开机时间不能为空")
    private Long startTime;
    @ApiModelProperty(value = "关机时间", required = true)
    @NotNull(message = "关机时间不能为空")
    private Long endTime;
}
