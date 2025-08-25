package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class NetworkProtocolCreateRequest {

    @ApiModelProperty(value = "协议名称")
    private String name;

    @ApiModelProperty(value = "协议层ID")
    private long layerId;

}
