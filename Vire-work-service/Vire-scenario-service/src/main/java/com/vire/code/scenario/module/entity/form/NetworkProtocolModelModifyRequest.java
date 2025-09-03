package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class NetworkProtocolModelModifyRequest {

    @ApiModelProperty(value = "协议模型名称")
    private String name;

    @ApiModelProperty(value = "协议层")
    private List<Layer> layers;

    @Data
    public static class Layer {
        @ApiModelProperty(value = "协议层ID")
        private Long id;
        @ApiModelProperty(value = "协议ID")
        private List<Long> protocolIds;
    }

}
