package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import java.util.List;


@Data
public class TemplateParamCreateRequest {

    @ApiModelProperty(value = "名称", required = true)
    @NotBlank(message = "名称不可为空")
    private String name;

    @ApiModelProperty(value = "显示名称", required = true)
    @NotBlank(message = "显示名称不可为空")
    private String displayName;

    @ApiModelProperty("默认值")
    private String defaultValue;

    @ApiModelProperty("候选值")
    private List<String> candidateValues;

    @ApiModelProperty(value = "值类型", required = true, allowableValues = "int,double,string,enum,struct")
    @Pattern(regexp = "int|double|string|enum|struct", message = "值类型取值不合法")
    private String valueType;

    @ApiModelProperty(value = "单位类型ID")
    private Long unitTypeId;

    @ApiModelProperty("默认值单位")
    private String defaultValueUnit;

    @ApiModelProperty("父ID")
    private Long parentId;

    @ApiModelProperty(value = "类型ID", required = true)
    @NotNull(message = "类型ID不可为空")
    private Long typeId;

}