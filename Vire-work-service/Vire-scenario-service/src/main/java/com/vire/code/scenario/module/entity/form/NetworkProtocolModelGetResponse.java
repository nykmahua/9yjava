package com.vire.code.scenario.module.entity.form;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class NetworkProtocolModelGetResponse {

    @ApiModelProperty(value = "协议层")
    private List<Layer> layers;

    @Data
    public static class Layer {
        @ApiModelProperty(value = "协议层ID")
        private Long id;
        @ApiModelProperty(value = "协议层名称")
        private String name;
        @ApiModelProperty(value = "协议列表")
        private List<Protocol> protocols;
    }

    @Data
    public static class Protocol {
        @ApiModelProperty(value = "协议ID")
        private Long id;
        @ApiModelProperty(value = "协议名称")
        private String name;
        @JsonIgnore
        private Long layerId;
    }

}
