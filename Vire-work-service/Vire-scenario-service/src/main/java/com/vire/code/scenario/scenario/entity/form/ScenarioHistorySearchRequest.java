package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 想定历史表查询请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-05-08 11:30:48
 */
@Data
@ApiModel(value = "SxdScenarioHistorySearchRequest", description = "想定历史表查询请求")
public class ScenarioHistorySearchRequest {

    @ApiModelProperty(value = "关键字")
    private String keyword;
}
