package com.vire.code.scenario.core.entity.model.scenario;

import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.scenario.core.entity.model.ScenarioBaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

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
@TableName("SCENARIO_ROUTE_PLAN")
@ApiModel(value = "ScenarioRoutePlan", description = "想定路径规划表实体类")
public class ScenarioRoutePlan extends ScenarioBaseEntity {
    /**
     * 路径名称
     */
    @ApiModelProperty("路径名称")
    @TableField("ROUTE_NAME")
    private String routeName;
    /**
     * 分配到平台
     */
    @ApiModelProperty("分配到平台")
    @TableField("PLATFORM_ID")
    private Long platformId;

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
}
