package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author limeijin@vire.cn
 * @since 2025/5/6 10:45
 */
@Data
public class SaveUserMetricPara {
    @ApiModelProperty("指标ID")
    private String id;
    @ApiModelProperty(value = "指标名称",required = true)
    private String metricsName;
    @ApiModelProperty("指标采集文件名称")
    private String txtFileName;
    @ApiModelProperty("指标采集文件内容")
    private String txtContent;
}
