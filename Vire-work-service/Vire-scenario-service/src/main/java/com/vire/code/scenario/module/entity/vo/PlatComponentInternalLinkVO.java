package com.vire.code.scenario.module.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PlatComponentInternalLinkVO {

    @ApiModelProperty(value = "ID")
    private Long id;

    @ApiModelProperty(value = "链接组件ID")
    private Long componentId;

    @ApiModelProperty(value = "被链接组件ID")
    private Long internalLinkComponentId;
}
