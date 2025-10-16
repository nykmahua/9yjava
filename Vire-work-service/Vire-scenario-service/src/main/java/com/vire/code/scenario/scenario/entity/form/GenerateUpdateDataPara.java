package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class GenerateUpdateDataPara {

    /**
     * 因子id
     */
    @NotNull(message = "因子id不能为空")
    @ApiModelProperty("因子id")
    private Long factorId;

    /**
     * 设置水平值
     */
    private double[] data;
}
