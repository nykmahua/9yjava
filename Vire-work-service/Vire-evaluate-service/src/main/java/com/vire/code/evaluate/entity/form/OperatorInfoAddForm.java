package com.vire.code.evaluate.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 算子信息 插入表单对象
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:47
 */
@ApiModel(value = "算子信息插入表单对象", description = "算子信息插入表单")
@Data
public class OperatorInfoAddForm  {

    @ApiModelProperty(value = "名称", required = false)
    private String name;

    @ApiModelProperty(value = "0基础类型、1自定义类型", required = false)
    private Integer type;

    @ApiModelProperty(value = "算子数据，暂定json string", required = false)
    private String data;

    @ApiModelProperty(value = "描述")
    private String description;

}
