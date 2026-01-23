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
 * 全局区域边界点表实体类
 * </p>
 *
 * @author xuek@vire.cn
 * @date 2026-01-20 17:52:39
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("AREA_LIBRARY_BOUNDARY_POINT")
@ApiModel(value = "ScenarioGlobalAreaBoundaryPoint", description = "全局区域边界点表实体类")
public class AreaLibraryBoundaryPoint extends BaseEntity {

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
     * 全局区域规划表ID
     */
    @ApiModelProperty("全局区域规划表ID")
    @TableField("AREA_PLAN_ID")
    private Long areaPlanId;
}
