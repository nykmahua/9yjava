package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class DSNodeModifyRequest {

    @ApiModelProperty(value = "节点名称")
    private String name;

    @ApiModelProperty(value = "分组名称")
    private String groupName;

    @ApiModelProperty(value = "引擎地址")
    private String engineUrl;

    @ApiModelProperty(value = "是否允许控制其他节点")
    private Boolean allowControlOthers;

    @ApiModelProperty(value = "实体列表")
    private List<String> entities;

    @ApiModelProperty(value = "类型列表")
    private List<String> types;

    @ApiModelProperty(value = "想定推演用户")
    private Long userId;

    @ApiModelProperty(value = "分发想定ID")
    private Long scenarioId;

}
