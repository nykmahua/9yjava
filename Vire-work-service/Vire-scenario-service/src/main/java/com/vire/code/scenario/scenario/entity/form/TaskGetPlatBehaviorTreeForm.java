package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@ApiModel(value = "获取平台行为树请求")
@Data
public class TaskGetPlatBehaviorTreeForm {

    @ApiModelProperty(value = "平台名称")
    @NotBlank(message = "平台名称不能为空")
    private String platformName;

    @ApiModelProperty(value = "任务名称")
    @NotBlank(message = "任务名称不能为空")
    private String processName;
}
