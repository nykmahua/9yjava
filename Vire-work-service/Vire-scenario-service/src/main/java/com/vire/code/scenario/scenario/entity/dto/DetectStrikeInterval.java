package com.vire.code.scenario.scenario.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DetectStrikeInterval {

    @ApiModelProperty(value = "目标")
    private String target;

    @ApiModelProperty(value = "间隔(s)")
    private double interval;

}
