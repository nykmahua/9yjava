package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import lombok.Data;

import java.math.BigDecimal;

/**
 * <p>
 * 想定环境模型表Vo类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2025-12-16 15:55:54
 */
@Data
@ApiModel(value = "EnvironmentalVo", description = "想定环境模型表Vo类")
public class EnvironmentalVo {

    private Long id;

    /**
     * 地表覆盖
     */
    @ApiModelProperty("地表覆盖")
    private String landCover;

    /**
     * 地形
     */
    @ApiModelProperty("地形")
    private String terrain;

    /**
     * 海况
     */
    @ApiModelProperty("海况")
    private String seaState;

    /**
     * 风速
     */
    @ApiModelProperty("风速")
    private BigDecimal windSpeed;

    /**
     * 风向
     */
    @ApiModelProperty("风向")
    private BigDecimal windDirection;

    /**
     * 云层范围最大值
     */
    @ApiModelProperty("云层范围最大值")
    private BigDecimal cloudRangeMax;

    /**
     * 云层范围最小值
     */
    @ApiModelProperty("云层范围最小值")
    private BigDecimal cloudRangeMin;

    /**
     * 含水密度
     */
    @ApiModelProperty("含水密度")
    private BigDecimal waterDensity;

    /**
     * 降雨高度
     */
    @ApiModelProperty("降雨高度")
    private BigDecimal rainfallHeight;

    /**
     * 降雨速度
     */
    @ApiModelProperty("降雨速度")
    private BigDecimal rainfallRate;

}
