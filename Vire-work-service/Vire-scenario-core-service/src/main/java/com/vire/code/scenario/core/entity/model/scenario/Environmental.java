package com.vire.code.scenario.core.entity.model.scenario;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * <p>
 * 想定环境模型表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-16 15:55:54
 */
@Data
@TableName("SXD_ENVIRONMENTAL")
@ApiModel(value = "Environmental", description = "想定环境模型表实体类")
public class Environmental {
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 地表覆盖
     */
    @ApiModelProperty("地表覆盖")
    @TableField("LAND_COVER")
    private String landCover;

    /**
     * 地形
     */
    @ApiModelProperty("地形")
    @TableField("TERRAIN")
    private String terrain;

    /**
     * 海况
     */
    @ApiModelProperty("海况")
    @TableField("SEA_STATE")
    private String seaState;

    /**
     * 风速
     */
    @ApiModelProperty("风速")
    @TableField("WIND_SPEED")
    private BigDecimal windSpeed;

    /**
     * 风向
     */
    @ApiModelProperty("风向")
    @TableField("WIND_DIRECTION")
    private BigDecimal windDirection;

    /**
     * 云层范围最大值
     */
    @ApiModelProperty("云层范围最大值")
    @TableField("CLOUD_RANGE_MAX")
    private BigDecimal cloudRangeMax;

    /**
     * 云层范围最小值
     */
    @ApiModelProperty("云层范围最小值")
    @TableField("CLOUD_RANGE_MIN")
    private BigDecimal cloudRangeMin;

    /**
     * 含水密度
     */
    @ApiModelProperty("含水密度")
    @TableField("WATER_DENSITY")
    private BigDecimal waterDensity;

    /**
     * 降雨高度
     */
    @ApiModelProperty("降雨高度")
    @TableField("RAINFALL_HEIGHT")
    private BigDecimal rainfallHeight;

    /**
     * 降雨速度
     */
    @ApiModelProperty("降雨速度")
    @TableField("RAINFALL_RATE")
    private BigDecimal rainfallRate;

    /**
     * 想定 ID
     */
    @ApiModelProperty(value = "想定ID")
    @TableField("SCENARIO_ID")
    private Long scenarioId;
}
