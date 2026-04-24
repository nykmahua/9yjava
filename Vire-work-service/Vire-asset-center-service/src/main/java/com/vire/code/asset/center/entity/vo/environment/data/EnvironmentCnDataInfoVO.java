package com.vire.code.asset.center.entity.vo.environment.data;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;


import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;

/**
 * <p>
 * 环境数据InfoVO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-04-22 13:48:47
 */
@Data
@ApiModel(value = "EnvironmentCnDataInfoVO", description = "环境数据InfoVO")
public class EnvironmentCnDataInfoVO {

    /**
     * ID
     */
    @ApiModelProperty("ID")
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
     * 气温
     */
    @ApiModelProperty("气温")
    private BigDecimal airTemperature;

    /**
     * 降水量
     */
    @ApiModelProperty("降水量")
    private BigDecimal precipitation;

    /**
     * 记录时间
     */
    @ApiModelProperty("记录时间")
    private LocalDateTime recordTime;

}
