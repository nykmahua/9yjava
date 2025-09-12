package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;


@Data
public class ModelParamCreateRequest {

    @ApiModelProperty(value = "名称", required = true)
    @NotBlank(message = "名称不可为空")
    private String name;

    @ApiModelProperty("显示名称")
    @NotBlank(message = "显示名称不可为空")
    private String displayName;

    @ApiModelProperty(value = "值")
    private String value;

    @ApiModelProperty("默认值")
    private String defaultValue;

    @ApiModelProperty(value = "值类型", required = true)
    @NotBlank(message = "值类型不可为空")
    private String valueType;

    @ApiModelProperty("候选值")
    private List<String> candidateValues;

    @ApiModelProperty("单位")
    private String unit;

    @ApiModelProperty("候选单位")
    private List<String> candidateUnits;

    @ApiModelProperty("描述")
    private String description;

    @ApiModelProperty(value = "模型ID", required = true)
    @NotNull(message = "模型ID不可为空")
    private Long modelId;

}