package com.vire.code.asset.center.entity.form.environment;


import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * <p>
 * 环境库修改请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-01-28 11:33:43
 */
@Data
@ApiModel(value = "EnvironmentLibraryEditRequest", description = "环境库修改请求")
public class EnvironmentLibraryEditRequest {

    @NotNull(message = "ID不能为空")
    private Long id;

    @ApiModelProperty(value = "环境名称", required = false)
    private String environmentName;

    @ApiModelProperty(value = "经度", required = false)
    private BigDecimal longitude;

    @ApiModelProperty(value = "纬度", required = false)
    private BigDecimal latitude;

    @ApiModelProperty(value = "地表覆盖层", required = false)
    private String landCover;

    @ApiModelProperty(value = "地形", required = false)
    private String terrain;

    @ApiModelProperty(value = "高程数据", required = false)
    private String altitudeData;

    @ApiModelProperty(value = "影像数据", required = false)
    private String imageData;

    @ApiModelProperty(value = "降雨速率", required = false)
    private BigDecimal rainfallRate;

    @ApiModelProperty(value = "下雨高度范围", required = false)
    private String rainAltitudeRange;

    @ApiModelProperty(value = "海况", required = false)
    private BigDecimal seaConditions;

    @ApiModelProperty(value = "沙尘暴可见度", required = false)
    private BigDecimal sandstormVisibility;

    @ApiModelProperty(value = "风速", required = false)
    private BigDecimal windSpeed;

    @ApiModelProperty(value = "风向", required = false)
    private BigDecimal windDirection;

    @ApiModelProperty(value = "云含水密度", required = false)
    private BigDecimal cloudWaterDensity;

    @ApiModelProperty(value = "云高范围", required = false)
    private BigDecimal cloudHeightRange;

    @ApiModelProperty(value = "大气类型", required = false)
    private String weatherType;

    @ApiModelProperty(value = "对流层高度", required = false)
    private BigDecimal troposphericHeight;

    @ApiModelProperty(value = "温度", required = false)
    private BigDecimal temperature;

    @ApiModelProperty(value = "压强", required = false)
    private BigDecimal intensityOfPressure;

    @ApiModelProperty(value = "相对湿度", required = false)
    private BigDecimal relativeHumidity;

    @ApiModelProperty(value = "水蒸气密度", required = false)
    private BigDecimal waterVapourDensity;

    @ApiModelProperty(value = "相对介电常数", required = false)
    private BigDecimal relativeDielectricConstant;

    @ApiModelProperty(value = "电导率", required = false)
    private BigDecimal conductivity;

    @ApiModelProperty(value = "土壤水分含量", required = false)
    private BigDecimal soilWaterContent;

    @ApiModelProperty(value = "地面粗糙度", required = false)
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
