package com.vire.code.asset.center.entity.form.environment;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 环境库查询请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-01-28 11:33:43
 */
@Data
@ApiModel(value = "EnvironmentLibrarySearchRequest", description = "环境库查询请求")
public class EnvironmentLibrarySearchRequest {

    @ApiModelProperty(value = "环境名称")
    private String environmentName;
}
