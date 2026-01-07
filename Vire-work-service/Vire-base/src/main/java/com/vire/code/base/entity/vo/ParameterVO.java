package com.vire.code.base.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class ParameterVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "ID")
    private Long id;

    @ApiModelProperty(value = "显示名称")
    private String displayName;

    @ApiModelProperty(value = "字段名称")
    private String name;

    @ApiModelProperty(value = "值")
    private Object value;

    @ApiModelProperty(value = "默认值")
    private String defaultValue;

    @ApiModelProperty(value = "值类型")
    private String valueType;

    @ApiModelProperty(value = "单位")
    private String unit;

    @ApiModelProperty(value = "值枚举值")
    private List<String> candidateValues;

    @ApiModelProperty(value = "单位枚举值")
    private List<String> candidateUnits;

    public void setValue(Object value) {
        if (Boolean.TRUE.toString().equals(value) || Boolean.FALSE.toString().equals(value)) {
            this.value = Boolean.valueOf(value.toString());
        } else {
            this.value = value;
        }
    }
}
