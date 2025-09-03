package com.vire.code.scenario.plugin.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class PluginArtifactGroupModifyRequest {

    @NotBlank(message = "组名称不可为空")
    @ApiModelProperty(value = "组名称")
    private String name;

}
