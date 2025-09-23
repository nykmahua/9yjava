package com.vire.code.scenario.common.entity.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ResourceFeatureVo {

    @ApiModelProperty(value = "主键")
    private Long id;

    @ApiModelProperty(value = "类型")
    private String type;

    @ApiModelProperty(value = "数据")
    private String data;

    @JsonIgnore
    private Long layerId;

}