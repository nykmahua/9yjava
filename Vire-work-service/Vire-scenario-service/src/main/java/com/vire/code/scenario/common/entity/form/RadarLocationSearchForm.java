package com.vire.code.scenario.common.entity.form;

import com.vire.code.scenario.scenario.utils.OptimismSelectUtil;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import javax.validation.constraints.NotNull;

@ApiModel(value = "雷达布局寻优")
@Data
public class RadarLocationSearchForm {

    @NotNull(message = "高度不能为空")
    private double radar1Height;

    @NotNull(message = "半径不能为空")
    private double radar1Radius;

    @NotNull(message = "高度不能为空")
    private double radar2Height;

    @NotNull(message = "半径不能为空")
    private double radar2Radius;

    @NotNull(message = "高程数据不能为空")
    private OptimismSelectUtil.DemData demData;
}
