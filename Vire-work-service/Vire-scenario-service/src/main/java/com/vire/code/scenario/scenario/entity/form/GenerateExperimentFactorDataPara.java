package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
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
    @NotBlank(message = "设计方法不能为空")
    @ApiModelProperty("设计方法")
    private String method;
    /**
     * 方法参数
     */
    @ApiModelProperty("方法参数   自由设计：{data:[1,2,3]},等间隔相对设计:{count:10,base:5,interval:3},等间隔均匀设计: {count:10,min:5,max:20}")
    private Map<String,Object> methodPara;
}
