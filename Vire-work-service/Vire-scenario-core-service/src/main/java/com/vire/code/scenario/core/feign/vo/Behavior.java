package com.vire.code.scenario.core.feign.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class Behavior implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "ID")
    private Long id;

    @ApiModelProperty(value = "行为名称")
    private String name;

    @ApiModelProperty(value = "脚本内容")
    private String content;

    @ApiModelProperty(value = "处理器名称")
    private String processorName;
}
