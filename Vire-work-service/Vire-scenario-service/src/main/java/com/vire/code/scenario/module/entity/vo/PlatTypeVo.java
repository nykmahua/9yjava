package com.vire.code.scenario.module.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;


@Data
public class PlatTypeVo {

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("显示名称")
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

    @ApiModelProperty("三维模型ID")
    private Long model3d;

    @ApiModelProperty("三维模型名称")
    private String model3dName;

    @ApiModelProperty(value = "三维模型文件ID")
    private Long model3dFile;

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

    @ApiModelProperty("创建时间")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy/MM/dd")
    private Date createTime;

    @ApiModelProperty("平台组件")
    private List<PlatComponentVo> components;

    @ApiModelProperty("参数")
    private List<PlatParamVo> params;

    @ApiModelProperty(value = "内部总线信息")
    private List<PlatComponentInternalLinkVO> internalLink;

}