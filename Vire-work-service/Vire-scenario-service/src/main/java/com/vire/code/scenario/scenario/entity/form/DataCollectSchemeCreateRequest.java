package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class DataCollectSchemeCreateRequest {

    @ApiModelProperty(value = "名称", required = true)
    @NotBlank(message = "名称不可为空")
    private String name;

    @ApiModelProperty(value = "显示名称", required = true)
    @NotBlank(message = "显示名称不可为空")
    private String displayName;

    @ApiModelProperty(value = "模板")
    private String template;

}
