package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class PlatformCopyRequest {

    @ApiModelProperty(value = "想定编辑id", required = true)
    @NotBlank(message = "想定编辑id不能为空")
    private String scenarioEditId;

    @ApiModelProperty(value = "需要复制的平台名称")
    @NotBlank(message = "平台名称不能为空")
    private String platformName;

    @ApiModelProperty(value = "需要复制的平台类型")
    @NotBlank(message = "平台类型不能为空")
    private String platformType;

}
