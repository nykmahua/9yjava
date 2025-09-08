package com.vire.code.evaluate.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@ApiModel(value = "算子信息更新表单对象", description = "算子信息更新表单")
@Data
public class OperatorInfoModifyForm {

    /**
     * 名称
     */
    @ApiModelProperty(value = "名称", required = false)
    private String name;

    /**
     * 0基础类型、1自定义类型
     */
    @ApiModelProperty(value = "0基础类型、1自定义类型", required = false)
    private Integer type;

    /**
     * 算子数据，暂定json string
     */
    @ApiModelProperty(value = "算子数据，暂定json string", required = false)
    private String data;

    @ApiModelProperty(value = "算子描述")
    private String description;

}
