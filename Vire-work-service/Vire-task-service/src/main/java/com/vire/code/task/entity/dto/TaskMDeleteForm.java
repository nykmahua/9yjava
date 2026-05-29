package com.vire.code.task.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
public class TaskMDeleteForm {

    @ApiModelProperty(value = "任务ID")
    @NotEmpty(message = "ID不能为空")
    private List<Long> ids;
}
