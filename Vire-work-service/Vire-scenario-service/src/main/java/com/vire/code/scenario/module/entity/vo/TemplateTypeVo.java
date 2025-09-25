package com.vire.code.scenario.module.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TemplateTypeVo {

    @ApiModelProperty("主键")
    private long id;

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("显示名称")
    private String displayName;

    @ApiModelProperty("类型")
    private String type;

    @ApiModelProperty("描述")
    private String description;

}