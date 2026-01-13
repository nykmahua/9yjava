package com.vire.code.scenario.core.entity.model.scenario;

import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.scenario.core.entity.model.ScenarioBaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * <p>
 * 路径规划航点表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-23 14:27:17
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("SCENARIO_ROUTE_WAY_POINT")
@ApiModel(value = "ScenarioRouteWayPoint", description = "想定路径规划航点表实体类")
public class ScenarioRouteWayPoint extends ScenarioBaseEntity {
    /**
     * 路径规划ID
     */
    @ApiModelProperty("路径规划ID")
    @TableField("ROUTE_PLAN_ID")
    private Long routePlanId;

    /**
     * 航点名称
     */
    @ApiModelProperty("航点名称")
    @TableField("WAYPOINT_NAME")
    private String waypointName;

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
     * 高度
     */
    @ApiModelProperty("高度")
    @TableField("ALTITUDE")
    private BigDecimal altitude;

    /**
     * 高度单位
     */
    @ApiModelProperty("高度单位")
    @TableField("ALTITUDE_UNIT")
    private String altitudeUnit;

    /**
     * 高度参考
     */
    @ApiModelProperty("高度参考")
    @TableField("ALTITUDE_REFERENCE")
    private String altitudeReference;

    /**
     * 跳转
     */
    @ApiModelProperty("跳转")
    @TableField("SKIP")
    private String skip;

    /**
     * 速度
     */
    @ApiModelProperty("速度")
    @TableField("SPEED")
    private BigDecimal speed;

    /**
     * 速度单位
     */
    @ApiModelProperty("速度单位")
    @TableField("SPEED_UNIT")
    private String speedUnit;

    /**
     * 爬升率
     */
    @ApiModelProperty("爬升率")
    @TableField("CLIMB_RATE")
    private BigDecimal climbRate;

    /**
     * 爬升率单位
     */
    @ApiModelProperty("爬升率单位")
    @TableField("CLIMB_RATE_UNIT")
    private String climbRateUnit;

    /**
     * 线性加速度
     */
    @ApiModelProperty("线性加速度")
    @TableField("LINEAR_ACCELERATION")
    private BigDecimal linearAcceleration;

    /**
     * 线性加速度单位
     */
    @ApiModelProperty("线性加速度单位")
    @TableField("LINEAR_ACCELERATION_UNIT")
    private String linearAccelerationUnit;

    /**
     * 径向加速度
     */
    @ApiModelProperty("径向加速度")
    @TableField("RADIAL_ACCELERATION")
    private BigDecimal radialAcceleration;

    /**
     * 径向加速度单位
     */
    @ApiModelProperty("径向加速度单位")
    @TableField("RADIAL_ACCELERATION_UNIT")
    private String radialAccelerationUnit;

    /**
     * 转弯方向
     */
    @ApiModelProperty("转弯方向")
    @TableField("TURN_DIRECTION")
    private String turnDirection;

    /**
     * 航点切换模式
     */
    @ApiModelProperty("航点切换模式")
    @TableField("WAYPOINT_MODE")
    private String waypointMode;

    /**
     * 路径结束
     */
    @ApiModelProperty(value = "路径结束")
    @TableField("ROUTE_END")
    private String routeEnd;

    @ApiModelProperty(value = "排序")
    @TableField("SORT")
    private Integer sort;
}
