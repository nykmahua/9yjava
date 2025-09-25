package com.vire.code.scenario.common.entity.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ResourceLayerVo {

    @ApiModelProperty(name = "主键")
    private Long id;

    @ApiModelProperty(value = "图层名称")
    private String name;

    @ApiModelProperty(value = "geojson")
    private String geojson;

    @ApiModelProperty(value = "是否可见")
    private boolean visible;

    @JsonIgnore
    private Long groupId;

}