package com.vire.code.scenario.scenario.entity.form;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 链路规则表修改请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-07-20 19:50:38
 */
@Data
@ApiModel(value = "ScenarioLinkRuleEditRequest", description = "链路规则表修改请求")
public class ScenarioLinkRuleEditRequest {

    @ApiModelProperty(value = "主键ID", required = false)
    private Long id;

    @ApiModelProperty(value = "规则JSON", required = false)
    private String ruleJson;

}
