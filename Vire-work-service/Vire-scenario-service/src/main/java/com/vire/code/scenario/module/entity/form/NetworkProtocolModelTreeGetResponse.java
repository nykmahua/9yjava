package com.vire.code.scenario.module.entity.form;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class NetworkProtocolModelTreeGetResponse {

    @ApiModelProperty(value = "分组")
    private List<Group> groups;

    @Data
    public static class Group {
        @ApiModelProperty(value = "分组ID")
        private Long id;
        @ApiModelProperty(value = "分组名称")
        private String name;
        @ApiModelProperty(value = "协议列表")
        private List<Model> models;
    }

    @Data
    public static class Model {
        @ApiModelProperty(value = "模型ID")
        private Long id;
        @ApiModelProperty(value = "模型名称")
        private String name;
        @JsonIgnore
        private Long groupId;
    }

}
