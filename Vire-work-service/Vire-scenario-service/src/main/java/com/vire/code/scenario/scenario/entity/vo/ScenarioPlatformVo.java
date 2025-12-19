package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import lombok.Data;

import java.math.BigDecimal;

/**
 * <p>
 * 想定平台表Vo类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2025-12-17 10:02:03
 */
@Data
@ApiModel(value = "ScenarioPlatformVo", description = "想定平台表Vo类")
public class ScenarioPlatformVo {

    private Long id;

    /**
     * 平台名称
     */
    @ApiModelProperty("平台名称")
    private String platformName;

    /**
     * 平台类型
     */
    @ApiModelProperty("平台类型")
    private String platformType;

    /**
     * 阵营
     */
    @ApiModelProperty("阵营")
    private String camp;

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
     * 高度
     */
    @ApiModelProperty("高度")
    private BigDecimal altitude;

    /**
     * 高度参考
     */
    @ApiModelProperty("高度参考")
    private String altitudeReference;

    /**
     * 想定ID
     */
    @ApiModelProperty("想定ID")
    private Long scenarioId;

    /**
     * 逻辑删除
     */
    @ApiModelProperty("逻辑删除")
    private String isDelete;

}
