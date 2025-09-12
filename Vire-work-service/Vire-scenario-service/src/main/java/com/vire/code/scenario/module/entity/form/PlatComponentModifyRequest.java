package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;


@Data
public class PlatComponentModifyRequest {

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("显示名称")
    private String displayName;

    @ApiModelProperty(value = "类型")
    private String type;

    @ApiModelProperty("组件ID")
    private Long componentId;

    @ApiModelProperty("平台类型ID")
    private Long platTypeId;

}