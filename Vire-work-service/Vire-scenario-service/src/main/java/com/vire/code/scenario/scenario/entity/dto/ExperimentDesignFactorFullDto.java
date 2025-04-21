package com.vire.code.scenario.scenario.entity.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/6 18:09
 */
@Data
public class ExperimentDesignFactorFullDto {
    /**
     * 因子ID
     */
    @ApiModelProperty("因子ID")
    private Long id;
    /**
     * 方案id
     */
    @ApiModelProperty("方案id")
    private Long designId;
    /**
     * 因子排序
     */
    @ApiModelProperty("因子排序")
    private Integer orderNum;
    /**
     * 因子名称
     */
    @ApiModelProperty("因子名称")
    private String name;
    /**
     * 因子类型
     */
    @ApiModelProperty("因子类型")
    private String type;
    /**
     * 参数名称
     */
    @ApiModelProperty("参数名称")
    private String paramName;
    /**
     * 参数类型
     */
    @ApiModelProperty("参数类型")
    private String paramType;
    /**
     * 参数单位
     */
    @ApiModelProperty("参数单位")
    private String paramUnit;
    /**
     * 平台名称
     */
    @ApiModelProperty("平台名称")
    private String platformName;
    /**
     * 平台类型名称
     */
    @ApiModelProperty("平台类型名称")
    private String plattypeName;

    /**
     * 设计方法
     */
    @ApiModelProperty("设计方法")
    private String designMethod;
    /**
     * 设计方法参数
     */
    @ApiModelProperty("设计方法参数")
    private String methodParams;
    /**
     * 水平值
     */
    @ApiModelProperty("水平值")
    private double[] values;
}
