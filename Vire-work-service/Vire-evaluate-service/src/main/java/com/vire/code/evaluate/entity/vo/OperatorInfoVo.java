package com.vire.code.evaluate.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 算子信息 VO 实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:47
 */
@Data
@ApiModel(value = "算子信息Vo对象", description = "算子信息")
public class OperatorInfoVo {

    @ApiModelProperty("主键")
    private Integer id;

    @ApiModelProperty("名称")
    private String name;

    @ApiModelProperty("0基础类型、1自定义类型")
    private Integer type;

    @ApiModelProperty("算子数据，暂定json string")
    private String data;

    @ApiModelProperty(value = "描述")
    private String description;

}
