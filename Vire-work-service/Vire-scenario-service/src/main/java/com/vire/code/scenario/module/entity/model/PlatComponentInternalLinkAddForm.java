package com.vire.code.scenario.module.entity.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PlatComponentInternalLinkAddForm {

    @ApiModelProperty(value = "平台类型ID")
    private Long platTypeId;

    @ApiModelProperty(value = "链接组件ID")
    private Long componentId;

    @ApiModelProperty(value = "被链接组件ID")
    private Long internalLinkComponentId;
}
