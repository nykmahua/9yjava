package com.vire.code.scenario.core.entity.vo.scenario.route;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class RouteWayPointVO {

    @ApiModelProperty("路径规划ID")
    private Long routePlanId;

    @ApiModelProperty("航点名称")
    private String waypointName;

    @ApiModelProperty("经度")
    private BigDecimal longitude;

    @ApiModelProperty("纬度")
    private BigDecimal latitude;

    @ApiModelProperty("高度")
    private BigDecimal altitude;

    @ApiModelProperty("高度单位")
    private String altitudeUnit;

    @ApiModelProperty("高度参考")
    private String altitudeReference;

    @ApiModelProperty("跳转")
    private String skip;

    @ApiModelProperty("速度")
    private BigDecimal speed;

    @ApiModelProperty("速度单位")
    private String speedUnit;

    @ApiModelProperty("爬升率")
    private BigDecimal climbRate;

    @ApiModelProperty("爬升率单位")
    private String climbRateUnit;

    @ApiModelProperty("线性加速度")
    private BigDecimal linearAcceleration;

    @ApiModelProperty("线性加速度单位")
    private String linearAccelerationUnit;

    @ApiModelProperty("径向加速度")
    private BigDecimal radialAcceleration;

    @ApiModelProperty("径向加速度单位")
    private String radialAccelerationUnit;

    @ApiModelProperty("转弯方向")
    private String turnDirection;

    @ApiModelProperty("航点切换模式")
    private String waypointMode;

    @ApiModelProperty(value = "路径结束")
    private String routeEnd;

    @ApiModelProperty(value = "排序")
    private Integer sort;

    private Long id;

    private Long scenarioId;

    private Long versionId;
}
