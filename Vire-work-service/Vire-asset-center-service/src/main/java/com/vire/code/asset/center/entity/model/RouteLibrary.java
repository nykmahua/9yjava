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
 * 路径规划表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 17:52:39
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("ROUTE_LIBRARY")
@ApiModel(value = "ROUTE_LIBRARY", description = "路径库实体类")
public class RouteLibrary extends BaseEntity {

    @ApiModelProperty("路径名称")
    @TableField("ROUTE_NAME")
    private String routeName;

    @ApiModelProperty(value = "起始点")
    @TableField("START_POINT")
    private String startPoint;

    @ApiModelProperty(value = "终点")
    @TableField("END_POINT")
    private String endPoint;

    @ApiModelProperty(value = "航程距离")
    @TableField("FLIGHT_DISTANCE")
    private BigDecimal flightDistance;
}
