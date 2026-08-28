package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("折线路径计算表单")
public class PolylineForm extends ScenarioCalculationForm {

    @ApiModelProperty("第一段距离（千米）")
    private Double distance;

    @ApiModelProperty("第二段距离（千米）")
    private Double distance1;

    @ApiModelProperty("第二段相对第一段的转向角")
    private Double heading;

    @ApiModelProperty("高度")
    private Double altitude;
}
