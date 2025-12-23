package com.vire.code.scenario.core.entity.vo.version;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class VersionVO{

    @ApiModelProperty(value = "版本ID")
    private Long id;

    @ApiModelProperty(value = "版本号")
    private String versionNumber;

    @ApiModelProperty(value = "描述")
    private String description;
}
