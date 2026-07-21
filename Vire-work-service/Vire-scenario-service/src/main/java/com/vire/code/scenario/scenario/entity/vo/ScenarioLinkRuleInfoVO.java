package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;



import lombok.Data;

/**
 * <p>
 * 链路规则表InfoVO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-07-20 19:50:38
 */
@Data
@ApiModel(value = "ScenarioLinkRuleInfoVO", description = "链路规则表InfoVO")
public class ScenarioLinkRuleInfoVO {

    /**
     * 主键ID
     */
    @ApiModelProperty("主键ID")
    private Long id;

    /**
     * 规则JSON
     */
    @ApiModelProperty("规则JSON")
    private String ruleJson;

}
