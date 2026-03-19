package com.vire.code.evaluate.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class IndicatorSystemNodeUpdateRequest {

    @ApiModelProperty(value = "ID")
    @NotNull(message = "ID不能为空")
    private Long id;

    @ApiModelProperty(value = "目标值")
    @NotNull(message = "目标值不能为空")
    private Double aimValue;
}
