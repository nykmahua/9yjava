package com.vire.code.asset.center.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.base.entity.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * <p>
 * 环境库实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-28 11:33:43
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("ENVIRONMENT_LIBRARY")
@ApiModel(value = "EnvironmentLibrary", description = "环境库实体类")
public class EnvironmentLibrary extends BaseEntity {

    /**
     * 环境名称
     */
    @ApiModelProperty("环境名称")
    @TableField("ENVIRONMENT_NAME")
    private String environmentName;

    /**
     * 经度
     */
    @ApiModelProperty("经度")
    @TableField("LONGITUDE")
    private BigDecimal longitude;

    /**
     * 纬度
     */
    @ApiModelProperty("纬度")
    @TableField("LATITUDE")
    private BigDecimal latitude;

    /**
     * 地表覆盖层
     */
    @ApiModelProperty("地表覆盖层")
    @TableField("LAND_COVER")
    private String landCover;

    /**
     * 地形
     */
    @ApiModelProperty("地形")
    @TableField("TERRAIN")
    private String terrain;

    /**
     * 高程数据
     */
    @ApiModelProperty("高程数据")
    @TableField("ALTITUDE_DATA")
    private String altitudeData;

    /**
     * 影像数据
     */
    @ApiModelProperty("影像数据")
    @TableField("IMAGE_DATA")
    private String imageData;

    /**
     * 降雨速率
     */
    @ApiModelProperty("降雨速率")
    @TableField("RAINFALL_RATE")
    private BigDecimal rainfallRate;

    /**
     * 下雨高度范围
     */
    @ApiModelProperty("下雨高度范围")
    @TableField("RAIN_ALTITUDE_RANGE")
    private String rainAltitudeRange;

    /**
     * 海况
     */
    @ApiModelProperty("海况")
    @TableField("SEA_CONDITIONS")
    private BigDecimal seaConditions;

    /**
     * 沙尘暴可见度
     */
    @ApiModelProperty("沙尘暴可见度")
    @TableField("SANDSTORM_VISIBILITY")
    private BigDecimal sandstormVisibility;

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
     * 云含水密度
     */
    @ApiModelProperty("云含水密度")
    @TableField("CLOUD_WATER_DENSITY")
    private BigDecimal cloudWaterDensity;

    /**
     * 云高范围
     */
    @ApiModelProperty("云高范围")
    @TableField("CLOUD_HEIGHT_RANGE")
    private BigDecimal cloudHeightRange;

    /**
     * 大气类型
     */
    @ApiModelProperty("大气类型")
    @TableField("WEATHER_TYPE")
    private String weatherType;

    /**
     * 对流层高度
     */
    @ApiModelProperty("对流层高度")
    @TableField("TROPOSPHERIC_HEIGHT")
    private BigDecimal troposphericHeight;

    /**
     * 温度
     */
    @ApiModelProperty("温度")
    @TableField("TEMPERATURE")
    private BigDecimal temperature;

    /**
     * 压强
     */
    @ApiModelProperty("压强")
    @TableField("INTENSITY_OF_PRESSURE")
    private BigDecimal intensityOfPressure;

    /**
     * 相对湿度
     */
    @ApiModelProperty("相对湿度")
    @TableField("RELATIVE_HUMIDITY")
    private BigDecimal relativeHumidity;

    /**
     * 水蒸气密度
     */
    @ApiModelProperty("水蒸气密度")
    @TableField("WATER_VAPOUR_DENSITY")
    private BigDecimal waterVapourDensity;

    /**
     * 相对介电常数
     */
    @ApiModelProperty("相对介电常数")
    @TableField("RELATIVE_DIELECTRIC_CONSTANT")
    private BigDecimal relativeDielectricConstant;

    /**
     * 电导率
     */
    @ApiModelProperty("电导率")
    @TableField("CONDUCTIVITY")
    private BigDecimal conductivity;

    /**
     * 土壤水分含量
     */
    @ApiModelProperty("土壤水分含量")
    @TableField("SOIL_WATER_CONTENT")
    private BigDecimal soilWaterContent;

    /**
     * 地面粗糙度
     */
    @ApiModelProperty("地面粗糙度")
    @TableField("GROUND_ROUGHNESS")
    private BigDecimal groundRoughness;

    @ApiModelProperty(value = "描述")
    @TableField("DESCRIPTION")
    private String description;

    @ApiModelProperty(value = "海拔")
    @TableField("ALTITUDE")
    private BigDecimal altitude;

    @ApiModelProperty(value = "环境类型")
    @TableField("ENVIRONMENT_TYPE")
    private String environmentType;

    @ApiModelProperty(value = "半径")
    @TableField("RADIUS")
    private BigDecimal radius;

    @ApiModelProperty(value = "罩子高度")
    @TableField("COVER_ALTITUDE")
    private BigDecimal coverAltitude;
}
