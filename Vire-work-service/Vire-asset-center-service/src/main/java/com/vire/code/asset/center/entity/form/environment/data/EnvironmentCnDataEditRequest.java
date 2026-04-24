package com.vire.code.asset.center.entity.form.environment.data;


import java.math.BigDecimal;
import java.time.LocalDateTime;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 环境数据修改请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-04-22 13:48:47
 */
@Data
@ApiModel(value = "EnvironmentCnDataEditRequest", description = "环境数据修改请求")
public class EnvironmentCnDataEditRequest {

    @ApiModelProperty(value = "ID", required = false)
    private Long id;

    @ApiModelProperty(value = "经度", required = false)
    private BigDecimal longitude;

    @ApiModelProperty(value = "纬度", required = false)
    private BigDecimal latitude;

    @ApiModelProperty(value = "气温", required = false)
    private BigDecimal airTemperature;

    @ApiModelProperty(value = "降水量", required = false)
    private BigDecimal precipitation;

    @ApiModelProperty(value = "记录时间", required = false)
    private LocalDateTime recordTime;

}
