package com.vire.code.scenario.core.entity.form.scenario.network;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 想定网络配置表查询请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-03 10:42:19
 */
@Data
@ApiModel(value = "ScenarioNetworkConfigSearchRequest", description = "想定网络配置表查询请求")
public class ScenarioNetworkConfigSearchRequest {

    @ApiModelProperty(value = "想定ID")
    private Long scenarioId;

    @ApiModelProperty(value = "关键字")
    private String keyword;
}
