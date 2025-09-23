package com.vire.code.scenario.common.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class ResourceLayerCreateRequest {

    @ApiModelProperty(value = "图层名称", required = true)
    @NotBlank(message = "名称不可为空")
    private String name;

    @ApiModelProperty(value = "geojson")
    private String geojson;

    @ApiModelProperty(value = "组ID", required = true)
    @NotNull(message = "组ID不可为空")
    private Long groupId;

}