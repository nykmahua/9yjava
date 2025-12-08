package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Pattern;
import java.util.List;


@Data
public class TemplateParamModifyRequest {

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("显示名称")
    private String displayName;

    @ApiModelProperty("默认值")
    private String defaultValue;

    @ApiModelProperty("候选值")
    private List<String> candidateValues;

    @ApiModelProperty(value = "值类型", allowableValues = "int,double,string,enum,struct")
    @Pattern(regexp = "int|double|string|enum|struct", message = "值类型取值不合法")
    private String valueType;

    @ApiModelProperty("单位类型ID")
    private Long unitTypeId;

    @ApiModelProperty("默认值单位")
    private String defaultValueUnit;

    @ApiModelProperty("父ID")
    private Long parentId;

    @ApiModelProperty("类型ID")
    private Long typeId;

}