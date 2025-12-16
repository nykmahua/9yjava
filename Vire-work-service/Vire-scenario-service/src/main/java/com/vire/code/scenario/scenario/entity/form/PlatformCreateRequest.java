package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * <p>
 * 想定平台表创建请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2025-12-16 15:55:54
 */
@Data
@ApiModel(value = "PlatformCreateRequest", description = "想定平台表创建请求")
public class PlatformCreateRequest {

    /**
     * 平台名称
     */
    @ApiModelProperty(value = "平台名称", required = false)
    private String platformName;

    /**
     * 平台类型
     */
    @ApiModelProperty(value = "平台类型", required = false)
    private String platformType;

    /**
     * 阵营
     */
    @ApiModelProperty(value = "阵营", required = false)
    private String camp;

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
     * 高度
     */
    @ApiModelProperty(value = "高度", required = false)
    private BigDecimal altitude;

    /**
     * 高度参考
     */
    @ApiModelProperty(value = "高度参考", required = false)
    private String altitudeReference;

    /**
     * 想定ID
     */
    @ApiModelProperty(value = "想定ID", required = false)
    private Long scenarioId;

    /**
     * 逻辑删除
     */
    @ApiModelProperty(value = "逻辑删除", required = false)
    private String isDelete;

}
