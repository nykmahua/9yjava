package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * <p>
 * 指挥链平台表创建请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2025-12-17 16:04:49
 */
@Data
@ApiModel(value = "ChainCommandPlatformCreateRequest", description = "指挥链平台表创建请求")
public class ChainCommandPlatformCreateRequest {

    /**
     * 平台ID
     */
    @ApiModelProperty(value = "平台ID", required = false)
    private Long platformId;

    /**
     * 想定ID
     */
    @ApiModelProperty(value = "想定ID", required = false)
    private Long scenarioId;

    /**
     * 指挥链ID
     */
    @ApiModelProperty(value = "指挥链ID", required = false)
    private Long chainId;

}
