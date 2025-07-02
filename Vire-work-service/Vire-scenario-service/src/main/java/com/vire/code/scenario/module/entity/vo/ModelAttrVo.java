package com.vire.code.scenario.module.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
@ApiModel(value = "模型属性")
public class ModelAttrVo {

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("名称")
    private String name;

    @Deprecated
    @ApiModelProperty("级别")
    private String level;

    @ApiModelProperty("间接归属")
    private String belongTo;

    @ApiModelProperty("直接归属")
    private String finalBelongTo;

    @ApiModelProperty("类型")
    private String type;

    @ApiModelProperty("单位")
    private String unit;

    @ApiModelProperty("最小值(负无穷为空)")
    private String minValue;

    @ApiModelProperty("最大值(正无穷为空)")
    private String maxValue;

    @ApiModelProperty("典型值")
    private List<String> typicalValues;

}
