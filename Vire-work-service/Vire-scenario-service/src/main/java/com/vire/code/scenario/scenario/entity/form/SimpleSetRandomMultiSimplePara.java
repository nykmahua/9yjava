package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 *
 * @author limeijin@vire.cn
 * @since 2025/4/15 11:10
 */
@Data
public class SimpleSetRandomMultiSimplePara {
    @ApiModelProperty("方案id")
    @NotNull(message = "方案id不能为空")
    private Long designId;

    @ApiModelProperty("样本集名称")
    @NotBlank(message = "样本集名称不能为空")
    private String dataSetName;

    @ApiModelProperty("样本数量")
    //@Min(value = 1,message = "样本数量不能小于1")
    //@NotNull(message = "样本数量不能为空")
    private Integer dataSize;

    /**
     * 蒙特卡洛仿真次数
     */
    private String mtklfzcs;


}
