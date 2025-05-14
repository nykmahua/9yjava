package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author limeijin@vire.cn
 * @since 2025/4/22 15:23
 */
@Data
@ApiModel("可选指标列表Vo")
public class MetricsInfoListVo {
    @ApiModelProperty("指标ID")
    private String id;
    @ApiModelProperty("指标名称")
    private String metricsName;
    @ApiModelProperty("指标类型")
    private String metricsType;
    @ApiModelProperty("是否系统内置")
    private Integer systemBuildIn;
}
