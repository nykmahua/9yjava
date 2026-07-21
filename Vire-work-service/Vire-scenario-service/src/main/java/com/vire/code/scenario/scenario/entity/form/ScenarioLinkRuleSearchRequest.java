package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 链路规则表查询请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-07-20 19:50:38
 */
@Data
@ApiModel(value = "ScenarioLinkRuleSearchRequest", description = "链路规则表查询请求")
public class ScenarioLinkRuleSearchRequest {

    @ApiModelProperty(value = "关键字")
    private String keyword;
}
