package com.vire.code.evaluate.entity.vo;

import com.vire.code.evaluate.entity.model.IndicatorInfo;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 指标信息 VO 实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @since 2024-07-12 13:56:46
 */
@Data
@ApiModel(value = "指标信息Vo对象", description = "指标信息")
public class IndicatorInfoVo {

    private Integer id;

    /**
     * 名称
     */
    @ApiModelProperty("名称")
    private String name;

    /**
     * 描述信息
     */
    @ApiModelProperty("描述信息")
    private String description;

    /**
     * 指标等级：1、2、3级指标
     */
    @ApiModelProperty("指标等级：1、2、3级指标")
    private Integer level;

    /**
     * 0基础类型、1自定义类型
     */
    @ApiModelProperty("0基础类型、1自定义类型")
    private Integer type;

    /**
     * 指标类型，静态指标0 动态指标1
     */
    @ApiModelProperty(value = "指标类型，静态指标0 动态指标1")
    private Integer indicatorType;

    /**
     * 指标自定义算子ID
     */
    @ApiModelProperty("指标自定义算子ID")
    private Integer indicatorOperatorId;

    /**
     * 指标自定义算子ID
     */
    @ApiModelProperty("指标自定义算子ID")
    private OperatorInfoVo indicatorOperator;

    @ApiModelProperty("数据绑定")
    private IndicatorInfo.DataBinding dataBinding;

}
