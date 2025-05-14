package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@ApiModel(value = "删除任务")
@Data
public class TaskDeleteForm {

    @ApiModelProperty(value = "平台名称")
    @NotBlank(message = "平台名称不能为空")
    private String platformName;

    @ApiModelProperty(value = "行为树名称", required = true)
    @NotBlank(message = "行为树名称不能为空")
    private String behaviorTreeName;
}
