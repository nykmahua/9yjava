package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.vire.code.scenario.scenario.consts.Constants;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/6 9:09
 */
@Data
@ApiModel("实验方案添加因子")
public class AddExperimentFactorPara {
    /**
     * 方案ID
     */
    @NotNull(message = "方案ID不能为空")
    @ApiModelProperty("方案ID")
    private Long designId;

    /**
     * 作用域
     */
    @NotNull(message = "作用域不能为空")
    @ApiModelProperty("作用域")
    private String scope;

    /**
     * 因子名称
     */
    @NotBlank(message = "因子名称不能为空")
    @ApiModelProperty(value = "因子名称")
    private String name;

    /**
     * 因子类型
     */
    @NotBlank(message = "因子类型不能为空")
    @ApiModelProperty("因子类型")
    private String type;

    /**
     * 参数名称
     */
    @NotBlank(message = "参数名称不能为空")
    @ApiModelProperty("参数名称")
    private String paramName;
    /**
     * 参数类型
     */
    @ApiModelProperty("参数类型")
    private String paramType = Constants.MACRO_VALUE_TYPE;

    @JsonSetter("paramType")
    public void jsonSetParamType(String paramType) {
        if (StringUtils.isNotBlank(paramType)) {
            this.paramType = Constants.MACRO_VALUE_TYPE;
        }
    }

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
    /**
     * 平台类型名称不能为空
     */
    @ApiModelProperty("平台类型名称")
    private String plattypeName;
}
