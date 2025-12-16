package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * <p>
 * 区域边界点表修改请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2025-12-16 15:22:05
 */
@Data
@ApiModel(value = "AreaBoundaryPointModifyRequest", description = "区域边界点表修改请求")
public class AreaBoundaryPointModifyRequest {

    /**
     * 经度
     */
    @ApiModelProperty(value = "经度", required = false)
    private BigDecimal longitude;

    /**
     * 纬度
     */
    @ApiModelProperty(value = "纬度", required = false)
    private BigDecimal latitude;

    /**
     * 顺序
     */
    @ApiModelProperty(value = "顺序", required = false)
    private Integer sort;

    /**
     * 想定ID
     */
    @ApiModelProperty(value = "想定ID", required = false)
    private Long scenarioId;

    /**
     * 区域规划表ID
     */
    @ApiModelProperty(value = "区域规划表ID", required = false)
    private Long areaPlanId;

    /**
     * 逻辑删除
     */
    @ApiModelProperty(value = "逻辑删除", required = false)
    private String isDelete;

}
