package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import lombok.Data;

import java.math.BigDecimal;

/**
 * <p>
 * 区域边界点表Vo类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2025-12-16 15:22:05
 */
@Data
@ApiModel(value = "AreaBoundaryPointVo", description = "区域边界点表Vo类")
public class AreaBoundaryPointVo {

    private Long id;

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
     * 顺序
     */
    @ApiModelProperty("顺序")
    private Integer sort;

    /**
     * 想定ID
     */
    @ApiModelProperty("想定ID")
    private Long scenarioId;

    /**
     * 区域规划表ID
     */
    @ApiModelProperty("区域规划表ID")
    private Long areaPlanId;

    /**
     * 逻辑删除
     */
    @ApiModelProperty("逻辑删除")
    private String isDelete;

}
