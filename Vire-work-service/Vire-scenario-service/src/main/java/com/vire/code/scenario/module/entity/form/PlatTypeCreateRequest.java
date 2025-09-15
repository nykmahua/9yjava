package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;


@Data
public class PlatTypeCreateRequest {

    @ApiModelProperty(value = "名称", required = true)
    @NotBlank(message = "名称不可为空")
    private String name;

    @ApiModelProperty(value = "显示名称")
    private String displayName;

    @ApiModelProperty("模板")
    private String template;

    @ApiModelProperty("图像文件ID")
    private Long image;

    @ApiModelProperty("一级分类")
    private String categoryLevel1;

    @ApiModelProperty("二级分类")
    private String categoryLevel2;

    @ApiModelProperty("三级分类")
    private String categoryLevel3;

    @ApiModelProperty("国家")
    private String state;

    @ApiModelProperty("标号")
    private String symbol;

    @ApiModelProperty("描述")
    private String description;

    @ApiModelProperty("作者")
    private String author;

    @ApiModelProperty("父级ID")
    private Long parentId;

}