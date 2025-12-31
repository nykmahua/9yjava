package com.vire.code.scenario.core.entity.form.scenario.area;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
@ApiModel(value = "区域规划删除数据")
public class ScenarioAreaPlanDeleteForm {

    @ApiModelProperty(value = "想定ID")
    @NotNull(message = "想定ID不能为空")
    private Long scenarioId;

    @ApiModelProperty(value = "区域规划ID")
    @NotNull(message = "区域规划ID不能为空")
    private Long id;
}
