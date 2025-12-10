package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 挂载方案切换请求
 * </p>
 *
 * @author hefs@vire.cn
 * @since 2025-12-10 14:13:28
 */
@Data
@ApiModel(value = "LoadoutSchemeSwitchRequest", description = "挂载方案切换请求")
public class LoadoutSchemeSwitchRequest {

    /**
     * 方案名称
     */
    @ApiModelProperty(value = "方案ID", required = true)
    private long schemeId;

}
