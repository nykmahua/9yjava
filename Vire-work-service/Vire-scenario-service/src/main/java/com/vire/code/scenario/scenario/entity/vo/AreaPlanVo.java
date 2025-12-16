package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import lombok.Data;

import java.math.BigDecimal;

/**
 * <p>
 * 区域规划表Vo类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2025-12-16 15:22:06
 */
@Data
@ApiModel(value = "AreaPlanVo", description = "区域规划表Vo类")
public class AreaPlanVo {

    private Long id;

    /**
     * 区域名称
     */
    @ApiModelProperty("区域名称")
    private String areaName;

    /**
     * 区域类型
     */
    @ApiModelProperty("区域类型")
    private String areaType;

    /**
     * 最小高度
     */
    @ApiModelProperty("最小高度")
    private BigDecimal minAltitude;

    /**
     * 最小高度单位
     */
    @ApiModelProperty("最小高度单位")
    private String minAltitudeUnit;

    /**
     * 最大高度
     */
    @ApiModelProperty("最大高度")
    private BigDecimal maxAltitude;

    /**
     * 最大高度单位
     */
    @ApiModelProperty("最大高度单位")
    private String maxAltitudeUnit;

    /**
     * 方位角
     */
    @ApiModelProperty("方位角")
    private BigDecimal azimuth;

    /**
     * 方位角单位
     */
    @ApiModelProperty("方位角单位")
    private String azimuthUnit;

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
