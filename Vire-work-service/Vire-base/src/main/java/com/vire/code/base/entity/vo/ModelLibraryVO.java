package com.vire.code.base.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ModelLibraryVO {

    @ApiModelProperty(value = "模型名称")
    private String module;
}
