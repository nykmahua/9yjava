package com.vire.code.scenario.module.entity.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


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