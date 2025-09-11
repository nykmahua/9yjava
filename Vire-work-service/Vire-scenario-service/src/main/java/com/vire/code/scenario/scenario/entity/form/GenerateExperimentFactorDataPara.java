package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.HashMap;
import java.util.Map;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/6 9:09
 */
@Data
public class GenerateExperimentFactorDataPara {

    /**
     * 因子id
     */
    @NotNull(message = "因子id不能为空")
    @ApiModelProperty("因子id")
    private Long factorId;
    /**
     * 设计方法
     */
    @ApiModelProperty("设计方法：EQUAL_INTERVAL_DESIGN（等间隔相对设计）、UNIFORM_INTERVAL_DESIGN（等间隔均匀设计）、FREE（自由设计）\n" +
            "随机方法: NORMAL_DIST（正态）、UNIFORM_DIST（均匀）\n" +
            "响应曲面设计：传NONE（无）")
    private String method;

    /**
     * 方法参数
     */
    @ApiModelProperty("方法参数   \n自由设计：{data:[1,2,3]},\n" +
            "等间隔相对设计:{count:10,base:5,interval:3},\n" +
            "等间隔均匀设计: {count:10,min:5,max:20}\n"+
            "随机方法参数   \n" +
            "正态分布：{mean:1,stdDev:1,min:0,max:1} (mean：均值,必填,stdDev:标准差,必填,min:最小值，非必填,max:最大值，非必填) \n" +
            "均匀分布: {min:最小值，必填,max:最大值，必填}")
    private Map<String, Object> methodPara = new HashMap<>();

    /**
     * 设置水平值
     */
    private double[] data;
}
