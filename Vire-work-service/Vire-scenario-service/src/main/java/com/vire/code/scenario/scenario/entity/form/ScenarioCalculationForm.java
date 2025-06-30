package com.vire.code.scenario.scenario.entity.form;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author
 * @description:
 * @date 2022/7/21 16:11
 */
@ApiModel("想定地图计算表单")
@Data
public class ScenarioCalculationForm {

    /**
     * 原点经度
     */
    @ApiModelProperty("原点经度")
    private double longitude;

    /**
     * 原点经度
     */
    @ApiModelProperty("原点纬度")
    private double latitude;

    /**
     * 角度
     */
    @ApiModelProperty("角度")
    private double angle;

}
