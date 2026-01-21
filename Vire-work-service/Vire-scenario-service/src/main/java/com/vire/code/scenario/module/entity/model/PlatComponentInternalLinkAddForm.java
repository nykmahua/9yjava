package com.vire.code.scenario.module.entity.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class PlatComponentInternalLinkAddForm {

    @ApiModelProperty(value = "平台类型ID")
    @NotNull(message = "平台类型ID不能为空")
    private Long platTypeId;

    @ApiModelProperty(value = "链接组件ID")
    @NotNull(message = "链接组件ID不能为空")
    private Long componentId;

    @ApiModelProperty(value = "被链接组件ID")
    @NotNull(message = "被链接组件ID不能为空")
    private Long internalLinkComponentId;

    @ApiModelProperty(value = "被链接组件名称")
    @NotBlank(message = "被链接组件名称不能为空")
    private String internalLinkComponentName;
}
