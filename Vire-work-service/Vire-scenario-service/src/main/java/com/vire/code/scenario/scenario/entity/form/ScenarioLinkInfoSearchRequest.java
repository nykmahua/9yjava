package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 想定-链路设置表查询请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-07-20 15:18:48
 */
@Data
@ApiModel(value = "ScenarioLinkInfoSearchRequest", description = "想定-链路设置表查询请求")
public class ScenarioLinkInfoSearchRequest {

    @ApiModelProperty(value = "关键字")
    private String keyword;
}
