package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * <p>
 * 路径规划表修改请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2025-12-16 14:18:49
 */
@Data
@ApiModel(value = "RoutePlanModifyRequest", description = "路径规划表修改请求")
public class RoutePlanModifyRequest {

    /**
     * 路径名称
     */
    @ApiModelProperty(value = "路径名称", required = false)
    private String routeName;

    /**
     * 路径结束
     */
    @ApiModelProperty(value = "路径结束", required = false)
    private String routeEnd;

    /**
     * 分配到平台
     */
    @ApiModelProperty(value = "分配到平台", required = false)
    private String allocToPlatform;

    /**
     * 入航点
     */
    @ApiModelProperty(value = "入航点", required = false)
    private String entryPoint;

    /**
     * 出航点
     */
    @ApiModelProperty(value = "出航点", required = false)
    private String departurePoint;

    /**
     * 航点名称
     */
    @ApiModelProperty(value = "航点名称", required = false)
    private String waypointName;

    /**
     * 经度
     */
    @ApiModelProperty(value = "经度", required = false)
    private BigDecimal logitude;

    /**
     * 纬度
     */
    @ApiModelProperty(value = "纬度", required = false)
    private BigDecimal latitude;

    /**
     * 高度
     */
    @ApiModelProperty(value = "高度", required = false)
    private BigDecimal altitude;

    /**
     * 高度单位
     */
    @ApiModelProperty(value = "高度单位", required = false)
    private String altitudeUnit;

    /**
     * 高度参考
     */
    @ApiModelProperty(value = "高度参考", required = false)
    private String altitudeReference;

    /**
     * 跳转
     */
    @ApiModelProperty(value = "跳转", required = false)
    private String skip;

    /**
     * 速度
     */
    @ApiModelProperty(value = "速度", required = false)
    private BigDecimal speed;

    /**
     * 速度单位
     */
    @ApiModelProperty(value = "速度单位", required = false)
    private String speedUnit;

    /**
     * 爬升率
     */
    @ApiModelProperty(value = "爬升率", required = false)
    private BigDecimal climbRate;

    /**
     * 爬升率单位
     */
    @ApiModelProperty(value = "爬升率单位", required = false)
    private String climbRateUnit;

    /**
     * 线性加速度
     */
    @ApiModelProperty(value = "线性加速度", required = false)
    private BigDecimal linearAcceleration;

    /**
     * 线性加速度单位
     */
    @ApiModelProperty(value = "线性加速度单位", required = false)
    private String linearAccelerationUnit;

    /**
     * 径向加速度
     */
    @ApiModelProperty(value = "径向加速度", required = false)
    private BigDecimal radialAcceleration;

    /**
     * 径向加速度单位
     */
    @ApiModelProperty(value = "径向加速度单位", required = false)
    private String radialAccelerationUnit;

    /**
     * 转弯方向
     */
    @ApiModelProperty(value = "转弯方向", required = false)
    private String turnDirection;

    /**
     * 航点切换模式
     */
    @ApiModelProperty(value = "航点切换模式", required = false)
    private String waypointMode;

    /**
     * 想定ID
     */
    @ApiModelProperty(value = "想定ID", required = false)
    private Long scenarioId;

    /**
     * 是否删除
     */
    @ApiModelProperty(value = "是否删除", required = false)
    private String isDelete;

}
