package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * <p>
 * 想定环境模型表创建请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2025-12-16 15:55:54
 */
@Data
@ApiModel(value = "EnvironmentalCreateRequest", description = "想定环境模型表创建请求")
public class EnvironmentalCreateRequest {

    /**
     * 地表覆盖
     */
    @ApiModelProperty(value = "地表覆盖", required = false)
    private String landCover;

    /**
     * 地形
     */
    @ApiModelProperty(value = "地形", required = false)
    private String terrain;

    /**
     * 海况
     */
    @ApiModelProperty(value = "海况", required = false)
    private String seaState;

    /**
     * 风速
     */
    @ApiModelProperty(value = "风速", required = false)
    private BigDecimal windSpeed;

    /**
     * 风向
     */
    @ApiModelProperty(value = "风向", required = false)
    private BigDecimal windDirection;

    /**
     * 云层范围最大值
     */
    @ApiModelProperty(value = "云层范围最大值", required = false)
    private BigDecimal cloudRangeMax;

    /**
     * 云层范围最小值
     */
    @ApiModelProperty(value = "云层范围最小值", required = false)
    private BigDecimal cloudRangeMin;

    /**
     * 含水密度
     */
    @ApiModelProperty(value = "含水密度", required = false)
    private BigDecimal waterDensity;

    /**
     * 降雨高度
     */
    @ApiModelProperty(value = "降雨高度", required = false)
    private BigDecimal rainfallHeight;

    /**
     * 降雨速度
     */
    @ApiModelProperty(value = "降雨速度", required = false)
    private BigDecimal rainfallRate;

}
