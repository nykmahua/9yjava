package com.vire.code.asset.center.entity.form.module;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class InstructionModuleEditForm {

    @ApiModelProperty(value = "ID不能为空")
    private Long id;

    @ApiModelProperty("模块名称")
    @NotBlank(message = "模块名称不能为空")
    private String name;

    @ApiModelProperty("父ID")
    private Long parentId;

    @ApiModelProperty("排序")
    @NotNull(message = "排序不能为空")
    private Integer sort;

    @ApiModelProperty("状态:1：启用；0禁用")
    @NotNull(message = "状态不能为空")
    private Integer status;

    @ApiModelProperty("图标")
    @NotBlank(message = "图标不能为空")
    private String icon;

    @ApiModelProperty("路由")
    @NotBlank(message = "路由不能为空")
    private String route;
}
