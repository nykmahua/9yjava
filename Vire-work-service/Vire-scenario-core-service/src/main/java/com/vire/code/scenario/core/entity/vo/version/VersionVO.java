package com.vire.code.scenario.core.entity.vo.version;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class VersionVO{

    @ApiModelProperty(value = "版本ID")
    private Long id;

    @JsonIgnore
    private Long businessId;

    @ApiModelProperty(value = "版本号")
    private String versionNumber;

    @ApiModelProperty(value = "描述")
    private String description;
}
