package com.vire.code.scenario.core.entity.form.scenario.task;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class ScenarioTaskAllocationEditForm {

    @ApiModelProperty(value = "ID")
    @NotNull(message = "ID不能为空")
    private Long id;

    @ApiModelProperty(value = "想定ID")
    @NotNull(message = "想定ID不能为空")
    private Long scenarioId;

    @ApiModelProperty("平台ID")
    @NotNull(message = "平台ID不能为空")
    private Long platformId;

    @ApiModelProperty("行为ID")
    @NotNull(message = "行为ID不能为空")
    private Long behaviorId;

    @ApiModelProperty("开始时间")
    @NotNull(message = "开始时间不能为空")
    private BigDecimal startTime;

    @ApiModelProperty("结束时间")
    @NotNull(message = "结束时间不能为空")
    private BigDecimal endTime;
}
