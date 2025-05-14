package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author limeijin@vire.cn
 * @since 2025/4/22 15:23
 */
@Data
@ApiModel("指标详情Vo")
public class MetricsInfoVo {
    @ApiModelProperty("指标ID")
    private String id;
    @ApiModelProperty("指标名称")
    private String metricsName;
    @ApiModelProperty("指标类型")
    private String metricsType;
    @ApiModelProperty("是否系统内置")
    private Integer systemBuildIn;
    @ApiModelProperty("指标采集文件名称")
    private String txtFileName;
    @ApiModelProperty("指标采集文件内容")
    private String txtContent;

    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    private Long createdBy;
    private Long updatedBy;
}
