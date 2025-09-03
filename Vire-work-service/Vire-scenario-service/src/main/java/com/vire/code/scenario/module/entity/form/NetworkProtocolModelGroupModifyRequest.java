package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class NetworkProtocolModelGroupModifyRequest {

    @ApiModelProperty(value = "协议模型组名称")
    private String name;

}
