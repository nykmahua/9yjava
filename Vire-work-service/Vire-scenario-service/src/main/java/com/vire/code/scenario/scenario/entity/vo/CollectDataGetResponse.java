package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class CollectDataGetResponse {
    @ApiModelProperty(value = "数据总量")
    private int totalSize;
    @ApiModelProperty(value = "表头")
    private List<String> headers;
    @ApiModelProperty(value = "数据")
    private List<List<String>> data;
}
