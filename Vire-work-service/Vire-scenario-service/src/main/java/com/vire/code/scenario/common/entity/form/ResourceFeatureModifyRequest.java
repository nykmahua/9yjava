package com.vire.code.scenario.common.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ResourceFeatureModifyRequest {

    @ApiModelProperty(value = "类型")
    private String type;

    @ApiModelProperty(value = "数据")
    private String data;

    @ApiModelProperty(value = "图层ID")
    private Long layerId;

}