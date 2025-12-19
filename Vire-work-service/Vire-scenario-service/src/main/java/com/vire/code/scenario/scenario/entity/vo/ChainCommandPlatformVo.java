package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import lombok.Data;

/**
 * <p>
 * 指挥链平台表Vo类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2025-12-17 16:04:49
 */
@Data
@ApiModel(value = "ChainCommandPlatformVo", description = "指挥链平台表Vo类")
public class ChainCommandPlatformVo {

    private Long id;

    /**
     * 平台ID
     */
    @ApiModelProperty("平台ID")
    private Long platformId;

    /**
     * 想定ID
     */
    @ApiModelProperty("想定ID")
    private Long scenarioId;

    /**
     * 指挥链ID
     */
    @ApiModelProperty("指挥链ID")
    private Long chainId;

}
