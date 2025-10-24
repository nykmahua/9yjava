package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ModelTypeModifyRequest {

    @ApiModelProperty("名称")
    private String name;

}