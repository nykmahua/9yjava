package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class NetworkProtocolModelCreateRequest {

    @ApiModelProperty(value = "协议模型名称")
    @NotBlank(message = "模型名称不可为空")
    private String name;

    @ApiModelProperty(value = "组ID")
    @NotNull(message = "组ID不可为空")
    private Long groupId;

}
