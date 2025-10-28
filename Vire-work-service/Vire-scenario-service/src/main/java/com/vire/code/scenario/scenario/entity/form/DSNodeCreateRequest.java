package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
public class DSNodeCreateRequest {

    @ApiModelProperty(value = "节点名称", required = true)
    @NotBlank(message = "节点名称不可为空")
    private String name;

    @ApiModelProperty(value = "分组名称")
    private String groupName;

    @ApiModelProperty(value = "引擎地址", required = true)
    @NotBlank(message = "节点名称不可为空")
    private String engineUrl;

    @ApiModelProperty(value = "是否允许控制其他节点")
    private boolean allowControlOthers;

    @ApiModelProperty(value = "实体列表")
    private List<String> entities;

    @ApiModelProperty(value = "类型列表")
    private List<String> types;

    @ApiModelProperty(value = "想定推演用户", required = true)
    @NotBlank(message = "想定推演用户ID不可为空")
    private Long userId;

}
