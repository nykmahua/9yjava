package com.vire.code.scenario.module.utils.script;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class PlatformTypeComponent extends BaseType {
    Component parentType;

    @ApiModelProperty(value = "内链组件名称")
    private List<String> internalLinkComponentName;
}
