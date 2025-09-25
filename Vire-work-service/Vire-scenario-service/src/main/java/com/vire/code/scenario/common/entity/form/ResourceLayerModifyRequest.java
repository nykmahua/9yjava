package com.vire.code.scenario.common.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ResourceLayerModifyRequest {

    @ApiModelProperty(value = "图层名称")
    private String name;

    @ApiModelProperty(value = "geojson")
    private String geojson;

    @ApiModelProperty(value = "是否可见")
    private boolean visible;

    @ApiModelProperty(value = "组ID")
    private Long groupId;

}