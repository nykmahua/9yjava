package com.vire.code.scenario.module.entity.form;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;


@Data
public class PlatComponentCreateRequest {

    @ApiModelProperty(value = "名称", required = true)
    @NotBlank(message = "名称不可为空")
    private String name;

    @ApiModelProperty(value = "显示名称")
    private String displayName;

    @ApiModelProperty("组件ID")
    private Long componentId;

    @ApiModelProperty("平台类型ID")
    private Long platTypeId;

}