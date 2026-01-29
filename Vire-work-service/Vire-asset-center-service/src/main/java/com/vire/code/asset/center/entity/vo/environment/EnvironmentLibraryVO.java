package com.vire.code.asset.center.entity.vo.environment;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * <p>
 * 环境库VO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-01-28 11:33:43
 */
@Data
@ApiModel(value = "EnvironmentLibraryVO", description = "环境库VO类")
public class EnvironmentLibraryVO {

    private Long id;

    /**
     * 环境名称
     */
    @ApiModelProperty("环境名称")
    private String environmentName;

    /**
     * 经度
     */
    @ApiModelProperty("经度")
    private BigDecimal longitude;

    /**
     * 纬度
     */
    @ApiModelProperty("纬度")
    private BigDecimal latitude;

    /**
     * 地表覆盖层
     */
    @ApiModelProperty("地表覆盖层")
    private String landCover;

    /**
     * 地形
     */
    @ApiModelProperty("地形")
    private String terrain;

    /**
     * 高程数据
     */
    @ApiModelProperty("高程数据")
    private String altitudeData;

    /**
     * 影像数据
     */
    @ApiModelProperty("影像数据")
    private String imageData;

    /**
     * 降雨速率
     */
    @ApiModelProperty("降雨速率")
    private BigDecimal rainfallRate;

    /**
     * 下雨高度范围
     */
    @ApiModelProperty("下雨高度范围")
    private String rainAltitudeRange;

    /**
     * 海况
     */
    @ApiModelProperty("海况")
    private BigDecimal seaConditions;

    /**
     * 沙尘暴可见度
     */
    @ApiModelProperty("沙尘暴可见度")
    private BigDecimal sandstormVisibility;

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
     * 云含水密度
     */
    @ApiModelProperty("云含水密度")
    private BigDecimal cloudWaterDensity;

    /**
     * 云高范围
     */
    @ApiModelProperty("云高范围")
    private BigDecimal cloudHeightRange;

    /**
     * 大气类型
     */
    @ApiModelProperty("大气类型")
    private String weatherType;

    /**
     * 对流层高度
     */
    @ApiModelProperty("对流层高度")
    private BigDecimal troposphericHeight;

    /**
     * 温度
     */
    @ApiModelProperty("温度")
    private BigDecimal temperature;

    /**
     * 压强
     */
    @ApiModelProperty("压强")
    private BigDecimal intensityOfPressure;

    /**
     * 相对湿度
     */
    @ApiModelProperty("相对湿度")
    private BigDecimal relativeHumidity;

    /**
     * 水蒸气密度
     */
    @ApiModelProperty("水蒸气密度")
    private BigDecimal waterVapourDensity;

    /**
     * 相对介电常数
     */
    @ApiModelProperty("相对介电常数")
    private BigDecimal relativeDielectricConstant;

    /**
     * 电导率
     */
    @ApiModelProperty("电导率")
    private BigDecimal conductivity;

    /**
     * 土壤水分含量
     */
    @ApiModelProperty("土壤水分含量")
    private BigDecimal soilWaterContent;

    /**
     * 地面粗糙度
     */
    @ApiModelProperty("地面粗糙度")
    private BigDecimal groundRoughness;

    @ApiModelProperty(value = "描述")
    private String description;

    @ApiModelProperty(value = "海拔")
    private BigDecimal altitude;

    @ApiModelProperty(value = "环境类型")
    private String environmentType;

    @ApiModelProperty(value = "半径")
    private BigDecimal radius;

    @ApiModelProperty(value = "罩子高度")
    private BigDecimal coverAltitude;

}
