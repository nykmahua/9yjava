package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/6 9:09
 */
@Data
@ApiModel("编辑实验方案因子")
public class EditExperimentFactorPara {
    /**
     * 因子ID
     */
    @NotNull(message = "因子ID不能为空")
    @ApiModelProperty("因子ID")
    private Long id;
    /**
     * 因子名称
     */
    @NotBlank(message = "因子名称不能为空")
    @ApiModelProperty(value = "因子名称")
    private String name;
    /**
     * 因子类型
     */
    @ApiModelProperty("因子类型")
    private String type;
    /**
     * 参数名称
     */
    @ApiModelProperty("参数名称")
    private String paramName;
    /**
     * 参数类型
     */
    @ApiModelProperty("参数类型")
    private String paramType;
    /**
     * 参数单位
     */
    @ApiModelProperty("参数单位")
    private String paramUnit;
    /**
     * 平台名称不能为空
     */
    @ApiModelProperty("平台名称")
    private String platformName;

}
