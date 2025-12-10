package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 挂载方案修改请求
 * </p>
 *
 * @author hefs@vire.cn
 * @since 2025-12-10 14:18:37
 */
@Data
@ApiModel(value = "LoadoutSchemeModifyRequest", description = "挂载方案修改请求")
public class LoadoutSchemeModifyRequest {

    /**
     * 方案名称
     */
    @ApiModelProperty(value = "方案名称", required = false)
    private String name;

}
