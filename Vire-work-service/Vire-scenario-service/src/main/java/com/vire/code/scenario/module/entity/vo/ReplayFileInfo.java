package com.vire.code.scenario.module.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class ReplayFileInfo {
    @ApiModelProperty(value = "名称")
    private String name;
    @ApiModelProperty(value = "大小(字节)")
    private long size;
}
