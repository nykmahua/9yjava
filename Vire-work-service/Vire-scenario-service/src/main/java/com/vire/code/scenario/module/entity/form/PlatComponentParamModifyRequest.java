package com.vire.code.scenario.module.entity.form;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class PlatComponentParamModifyRequest {

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("显示名称")
    private String displayName;

    @ApiModelProperty("值")
    private String value;

    @ApiModelProperty("默认值")
    private String defaultValue;

    @ApiModelProperty("值类型")
    private String valueType;

    @ApiModelProperty("候选值")
    private List<String> candidateValues;

    @ApiModelProperty("单位")
    private String unit;

    @ApiModelProperty("候选单位")
    private List<String> candidateUnits;

    @ApiModelProperty("描述")
    private String description;

}