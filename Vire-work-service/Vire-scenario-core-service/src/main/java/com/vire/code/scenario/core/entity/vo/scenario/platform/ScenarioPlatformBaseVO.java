package com.vire.code.scenario.core.entity.vo.scenario.platform;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ScenarioPlatformBaseVO {

    @ApiModelProperty(value = "平台ID")
    private String id;

    @ApiModelProperty(value = "平台名称")
    private String platformName;

    @ApiModelProperty(value = "平台类型")
    private String platformType;
}
