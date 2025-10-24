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

    @Deprecated
    @ApiModelProperty("一级分类")
    private String categoryLevel1;

    @Deprecated
    @ApiModelProperty("二级分类")
    private String categoryLevel2;

    @Deprecated
    @ApiModelProperty("三级分类")
    private String categoryLevel3;

    @ApiModelProperty("国别")
    private String state;

    @ApiModelProperty("阵营")
    private String side;

    @ApiModelProperty("三维模型")
    private Long model3d;

    @ApiModelProperty("标号")
    private String symbol;

    @ApiModelProperty("描述")
    private String description;

    @ApiModelProperty("作者")
    private String author;

    @ApiModelProperty("分类ID")
    private Long categoryId;

    @ApiModelProperty("父级ID")
    private Long parentId;

    @ApiModelProperty(value = "模板ID")
    private Long templateId;

    @ApiModelProperty(value = "是否是模板类型")
    private boolean templateType;

}