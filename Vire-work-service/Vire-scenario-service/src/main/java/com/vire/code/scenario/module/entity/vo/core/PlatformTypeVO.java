package com.vire.code.scenario.module.entity.vo.core;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class PlatformTypeVO {

    @ApiModelProperty(value = "ID")
    private Long id;

    @ApiModelProperty(value = "平台类型名称")
    private String name;

    @ApiModelProperty(value = "分类名称")
    private String categoryName;

    @ApiModelProperty(value = "国家")
    private String state;

    @ApiModelProperty(value = "阵营")
    private String side;
}
