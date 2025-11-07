package com.vire.code.evaluate.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DataSetInfoModifyRequest {

    @ApiModelProperty(value = "数据集名称")
    private String name;

}


