package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * <p>
 * 路径规划表Vo类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2025-12-16 14:18:49
 */
@Data
@ApiModel(value = "RoutePlanVo", description = "路径规划表Vo类")
public class RoutePlanVo {

    private Long id;

    /**
     * 路径名称
     */
    @ApiModelProperty("路径名称")
    private String routeName;

    /**
     * 路径结束
     */
    @ApiModelProperty("路径结束")
    private String routeEnd;

    /**
     * 分配到平台
     */
    @ApiModelProperty("分配到平台")
    private String allocToPlatform;

    /**
     * 入航点
     */
    @ApiModelProperty("入航点")
    private String entryPoint;

    /**
     * 出航点
     */
    @ApiModelProperty("出航点")
    private String departurePoint;

    /**
     * 航点名称
     */
    @ApiModelProperty("航点名称")
    private String waypointName;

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
     * 高度
     */
    @ApiModelProperty("高度")
    private BigDecimal altitude;

    /**
     * 高度单位
     */
    @ApiModelProperty("高度单位")
    private String altitudeUnit;

    /**
     * 高度参考
     */
    @ApiModelProperty("高度参考")
    private String altitudeReference;

    /**
     * 跳转
     */
    @ApiModelProperty("跳转")
    private String skip;

    /**
     * 速度
     */
    @ApiModelProperty("速度")
    private BigDecimal speed;

    /**
     * 速度单位
     */
    @ApiModelProperty("速度单位")
    private String speedUnit;

    /**
     * 爬升率
     */
    @ApiModelProperty("爬升率")
    private BigDecimal climbRate;

    /**
     * 爬升率单位
     */
    @ApiModelProperty("爬升率单位")
    private String climbRateUnit;

    /**
     * 线性加速度
     */
    @ApiModelProperty("线性加速度")
    private BigDecimal linearAcceleration;

    /**
     * 线性加速度单位
     */
    @ApiModelProperty("线性加速度单位")
    private String linearAccelerationUnit;

    /**
     * 径向加速度
     */
    @ApiModelProperty("径向加速度")
    private BigDecimal radialAcceleration;

    /**
     * 径向加速度单位
     */
    @ApiModelProperty("径向加速度单位")
    private String radialAccelerationUnit;

    /**
     * 转弯方向
     */
    @ApiModelProperty("转弯方向")
    private String turnDirection;

    /**
     * 航点切换模式
     */
    @ApiModelProperty("航点切换模式")
    private String waypointMode;

    /**
     * 想定ID
     */
    @ApiModelProperty("想定ID")
    private Long scenarioId;

    /**
     * 是否删除
     */
    @ApiModelProperty("是否删除")
    private String isDelete;

}
