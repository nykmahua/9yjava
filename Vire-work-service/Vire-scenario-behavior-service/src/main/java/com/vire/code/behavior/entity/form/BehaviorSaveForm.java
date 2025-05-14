package com.vire.code.behavior.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class BehaviorSaveForm {

    @ApiModelProperty(value = "行为ID", required = true)
    @NotNull(message = "行为ID不能为空")
    private Long id;

    @ApiModelProperty(value = "行为内容", required = true)
    @NotBlank(message = "行为内容不能为空")
    private String content;
}
