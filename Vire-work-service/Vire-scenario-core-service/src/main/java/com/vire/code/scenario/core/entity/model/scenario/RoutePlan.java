package com.vire.code.scenario.core.entity.model.scenario;

import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.scenario.core.entity.model.BaseEntity;
import com.vire.code.scenario.core.entity.model.ScenarioBaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * <p>
 * 路径规划表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-16 14:18:49
 */

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("SXD_ROUTE_PLAN")
@ApiModel(value = "RoutePlan", description = "路径规划表实体类")
public class RoutePlan extends ScenarioBaseEntity {
    /**
     * 路径名称
     */
    @ApiModelProperty("路径名称")
    @TableField("ROUTE_NAME")
    private String routeName;

    /**
     * 路径结束
     */
    @ApiModelProperty("路径结束")
    @TableField("ROUTE_END")
    private String routeEnd;

    /**
     * 分配到平台
     */
    @ApiModelProperty("分配到平台")
    @TableField("ALLOC_TO_PLATFORM")
    private String allocToPlatform;

    /**
     * 入航点
     */
    @ApiModelProperty("入航点")
    @TableField("ENTRY_POINT")
    private String entryPoint;

    /**
     * 出航点
     */
    @ApiModelProperty("出航点")
    @TableField("DEPARTURE_POINT")
    private String departurePoint;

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
}
