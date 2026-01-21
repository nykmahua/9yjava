package com.vire.code.scenario.core.entity.form.scenario.global.area;

import com.vire.code.scenario.core.entity.form.scenario.area.ScenarioAreaPlanAddForm;
import com.vire.code.scenario.core.entity.vo.scenario.Point;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class ScenarioGlobalAreaPlanEditForm {

    @ApiModelProperty(value = "ID",required = true)
    @NotNull(message = "ID不能为空")
    private Long id;

    @ApiModelProperty(value = "填充颜色")
    private String fillColor;

    @ApiModelProperty(value = "边界颜色")
    private String lineColor;

    @ApiModelProperty(value = "边界点")
    private List<Point> pointLists;

}
