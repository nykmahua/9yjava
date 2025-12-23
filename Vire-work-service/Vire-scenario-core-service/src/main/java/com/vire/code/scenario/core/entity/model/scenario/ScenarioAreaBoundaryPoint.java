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
 * 区域边界点表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2025-12-16 15:22:05
 */

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("SCENARIO_AREA_BOUNDARY_POINT")
@ApiModel(value = "ScenarioAreaBoundaryPoint", description = "想定区域边界点表实体类")
public class ScenarioAreaBoundaryPoint extends ScenarioBaseEntity {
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
     * 顺序
     */
    @ApiModelProperty("顺序")
    @TableField("SORT")
    private Integer sort;

    /**
     * 区域规划表ID
     */
    @ApiModelProperty("区域规划表ID")
    @TableField("AREA_PLAN_ID")
    private Long areaPlanId;
}
