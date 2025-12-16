package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * <p>
 * 区域规划表修改请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2025-12-16 15:22:06
 */
@Data
@ApiModel(value = "AreaPlanModifyRequest", description = "区域规划表修改请求")
public class AreaPlanModifyRequest {

    /**
     * 区域名称
     */
    @ApiModelProperty(value = "区域名称", required = false)
    private String areaName;

    /**
     * 区域类型
     */
    @ApiModelProperty(value = "区域类型", required = false)
    private String areaType;

    /**
     * 最小高度
     */
    @ApiModelProperty(value = "最小高度", required = false)
    private BigDecimal minAltitude;

    /**
     * 最小高度单位
     */
    @ApiModelProperty(value = "最小高度单位", required = false)
    private String minAltitudeUnit;

    /**
     * 最大高度
     */
    @ApiModelProperty(value = "最大高度", required = false)
    private BigDecimal maxAltitude;

    /**
     * 最大高度单位
     */
    @ApiModelProperty(value = "最大高度单位", required = false)
    private String maxAltitudeUnit;

    /**
     * 方位角
     */
    @ApiModelProperty(value = "方位角", required = false)
    private BigDecimal azimuth;

    /**
     * 方位角单位
     */
    @ApiModelProperty(value = "方位角单位", required = false)
    private String azimuthUnit;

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
