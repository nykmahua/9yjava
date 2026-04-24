package com.vire.code.asset.center.entity.form.environment.data;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * <p>
 * 环境数据查询请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-04-22 13:48:47
 */
@Data
@ApiModel(value = "EnvironmentCnDataSearchRequest", description = "环境数据查询请求")
public class EnvironmentCnDataSearchRequest {

    @ApiModelProperty(value = "关键字")
    private String keyword;

    @ApiModelProperty(value = "经度")
    private BigDecimal longitude = BigDecimal.ZERO;

    @ApiModelProperty(value = "纬度")
    private BigDecimal latitude = BigDecimal.ZERO;

    @ApiModelProperty(value = "高度")
    private BigDecimal altitude = BigDecimal.ZERO;
}
