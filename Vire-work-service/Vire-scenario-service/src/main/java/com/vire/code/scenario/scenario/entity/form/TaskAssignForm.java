package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@ApiModel(value = "任务分配信息")
@Data
public class TaskAssignForm {

    @ApiModelProperty(value = "平台名称")
    @NotBlank(message = "平台名称不能为空")
    private String platformName;

    @ApiModelProperty(value = "行为树ID", required = true)
    @NotNull(message = "行为树ID不能为空")
    private Long behaviorId;

    @ApiModelProperty(value = "开机时间", required = true)
    @NotNull(message = "开机时间不能为空")
    private Long startTime;
    @ApiModelProperty(value = "关机时间", required = true)
    @NotNull(message = "关机时间不能为空")
    private Long endTime;

    @ApiModelProperty(value = "行为树节点内容")
//    @NotBlank(message = "行为树内容不能为空")
    private String actionJson = "";

    @ApiModelProperty(value = "操作;create:新增;update:修改")
//    @NotBlank(message = "操作不能为空")
    private String operator;
}
