package com.vire.code.scenario.core.entity.form.scenario.task;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class ScenarioTaskAllocationDeleteForm {

    @ApiModelProperty(value = "想定ID")
    @NotNull(message = "想定ID不能为空")
    private Long scenarioId;

    @ApiModelProperty(value = "平台ID")
    @NotNull(message = "平台ID不能为空")
    private List<Long> platformIdList;

    @ApiModelProperty(value = "行为ID")
    private Long behaviorId;
}
