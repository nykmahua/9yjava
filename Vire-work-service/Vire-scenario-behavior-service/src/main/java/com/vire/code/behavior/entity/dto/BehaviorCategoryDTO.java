package com.vire.code.behavior.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class BehaviorCategoryDTO {

    @ApiModelProperty(value = "行为树ID")
    private Long id;

    @ApiModelProperty(value = "行为树名称")
    private String name;

    @ApiModelProperty(value = "脚本内容")
    private String content;

    @ApiModelProperty(value = "处理器名称")
    private String processorName;
}
