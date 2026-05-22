package com.vire.code.behavior.entity.vo.v2.behavior.library;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class BehaviorParamJSONVO {

    @ApiModelProperty(value = "类型")
    private String type;

    @ApiModelProperty(value = "显示字段")
    private String declaration;

    @ApiModelProperty(value = "是否显示")
    private String isExtern;

    @ApiModelProperty(value = "值")
    private String value;

    @ApiModelProperty(value = "单位")
    private String unit;

    @ApiModelProperty(value = "最小值")
    private String min;

    @ApiModelProperty(value = "最大值")
    private String max;
}
