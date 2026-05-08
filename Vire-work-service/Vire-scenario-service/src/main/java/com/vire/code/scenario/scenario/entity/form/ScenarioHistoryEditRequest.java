package com.vire.code.scenario.scenario.entity.form;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * <p>
 * 想定历史表修改请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-05-08 11:30:48
 */
@Data
@ApiModel(value = "SxdScenarioHistoryEditRequest", description = "想定历史表修改请求")
public class ScenarioHistoryEditRequest {

    @ApiModelProperty(value = "想定ID")
    @NotNull(message = "想定ID不能为空")
    private Long scenarioId;

    @ApiModelProperty(value = "回退版本ID")
    @NotNull(message = "回退版本ID不能为空")
    private Long resetVersionId;

}
