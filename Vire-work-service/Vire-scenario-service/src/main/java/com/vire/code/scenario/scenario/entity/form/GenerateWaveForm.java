package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("曲线和梳形路径计算表单")
public class GenerateWaveForm extends ScenarioCalculationForm {

    @ApiModelProperty("总点数")
    private Integer pointCount;

    @ApiModelProperty("点间距（千米）")
    private Double distanceM;

    @ApiModelProperty("路径振幅（千米）")
    private Double amplitudeM;

    @ApiModelProperty("每两个点之间插入的点数，仅曲线路径使用")
    private int insertCount = 10;

    @ApiModelProperty("高度")
    private Double altitude;
}
