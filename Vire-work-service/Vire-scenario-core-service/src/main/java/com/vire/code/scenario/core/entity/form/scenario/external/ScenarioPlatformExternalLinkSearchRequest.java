package com.vire.code.scenario.core.entity.form.scenario.external;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 想定平台外部链接查询请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-03 12:19:04
 */
@Data
@ApiModel(value = "ScenarioPlatformExternalLinkSearchRequest", description = "想定平台外部链接查询请求")
public class ScenarioPlatformExternalLinkSearchRequest {

    @ApiModelProperty(value = "关键字")
    private String keyword;
}
