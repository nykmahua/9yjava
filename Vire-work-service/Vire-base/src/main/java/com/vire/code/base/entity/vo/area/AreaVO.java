package com.vire.code.base.entity.vo.area;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AreaVO {

    @ApiModelProperty("想定ID")
    private Long scenarioId;

    @ApiModelProperty(value = "版本ID")
    private Long versionId;

    @ApiModelProperty("区域名称")
    private String areaName;

    @ApiModelProperty("区域类型")
    private String areaType;

    @ApiModelProperty("最小高度")
    private BigDecimal minAltitude;

    @ApiModelProperty("最小高度单位")
    private String minAltitudeUnit;

    @ApiModelProperty("最大高度")
    private BigDecimal maxAltitude;

    @ApiModelProperty("最大高度单位")
    private String maxAltitudeUnit;

    @ApiModelProperty("方位角")
    private BigDecimal azimuth;

    @ApiModelProperty("方位角单位")
    private String azimuthUnit;

    @ApiModelProperty("填充颜色")
    private String fillColor;

    @ApiModelProperty("边界颜色")
    private String boundaryColor;

    @ApiModelProperty(value = "左上角经度")
    @TableField("LEFT_LONGITUDE")
    private BigDecimal leftLongitude;

    @ApiModelProperty(value = "左上角纬度")
    @TableField("LEFT_LATITUDE")
    private BigDecimal leftLatitude;

    @ApiModelProperty(value = "网格长度")
    @TableField("GRID_LENGTH")
    private BigDecimal gridLength;

    @ApiModelProperty(value = "横向网格数")
    @TableField("CROSSWISE")
    private Integer crosswise;

    @ApiModelProperty(value = "纵向网格数")
    @TableField("LENGTHWAYS")
    private Integer lengthways;

    @ApiModelProperty(value = "中心经度")
    private BigDecimal centerLongitude;

    @ApiModelProperty(value = "中心纬度")
    private BigDecimal centerLatitude;

    @ApiModelProperty(value = "最大半径")
    private BigDecimal maximumRadius;

    @ApiModelProperty(value = "最大半径单位")
    private String maximumRadiusUnit;

    @ApiModelProperty(value = "最小半径")
    private BigDecimal minimumRadius;

    @ApiModelProperty(value = "最小半径单位")
    private String minimumRadiusUnit;

    @ApiModelProperty(value = "横轴长度")
    private BigDecimal horizontalLength;

    @ApiModelProperty(value = "横轴长度单位")
    private String horizontalLengthUnit;

    @ApiModelProperty(value = "纵轴长度")
    private BigDecimal verticalLength;

    @ApiModelProperty(value = "纵轴长度单位")
    private String verticalLengthUnit;

    @ApiModelProperty(value = "起始角度")
    private BigDecimal startAngle;

    @ApiModelProperty(value = "起始角度单位")
    private String startAngleUnit;

    @ApiModelProperty(value = "终止角度")
    private BigDecimal endAngle;

    @ApiModelProperty(value = "终止角度单位")
    private String endAngleUnit;
}
