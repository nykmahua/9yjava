package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author limeijin@vire.cn
 * @since 2024/11/7 16:02
 */
@Data
public class ExperimentParamListVo {
    /**
     * 作用域
     */
    @ApiModelProperty("作用域")
    private String scope;

    /**
     * 参数名称
     */
    @ApiModelProperty("参数名称")
    private String paramName;

    /**
     * 参数中文说明
     */
    @ApiModelProperty("参数中文说明")
    private String label;

    /**
     * 参数值类型
     */
    @ApiModelProperty("参数值类型")
    private String valueType;

    /**
     * 参数单位
     */
    @ApiModelProperty("参数单位")
    private String paramUnit;
    /**
     * 平台名称
     */
    @ApiModelProperty("平台名称")
    private String platformName;
    /**
     * 平台类型名称
     */
    @ApiModelProperty("平台类型名称")
    private String plattypeName;
}
