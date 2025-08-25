package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class NetworkProtocolModifyRequest {

    @ApiModelProperty(value = "协议层名称")
    private String name;


    @ApiModelProperty(value = "协议层ID")
    private Long layerId;

}
