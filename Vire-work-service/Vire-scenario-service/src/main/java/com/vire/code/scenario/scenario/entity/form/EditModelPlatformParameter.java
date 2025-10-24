package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class EditModelPlatformParameter {
    @ApiModelProperty(value = "ID")
    @NotNull(message = "ID不能为空")
    private Long id;
    @ApiModelProperty(value = "模型名称")
    private String name;
    @ApiModelProperty(value = "阵营")
    private String side;
    @ApiModelProperty(value = "经度")
    private double longitude;
    @ApiModelProperty(value = "纬度")
    private double latitude;
    @ApiModelProperty(value = "高度")
    private double altitude;
    @ApiModelProperty(value = "高度单位")
    private String altitudeUnit;
    @ApiModelProperty(value = "探测范围")
    private double detectRange;
    @ApiModelProperty(value = "探测范围单位")
    private String detectRangeUnit;
    @ApiModelProperty(value = "探测概率")
    private double detectProbability;
    @ApiModelProperty(value = "探测频率")
    private double detectFrequency;
    @ApiModelProperty(value = "识别概率")
    private double recognitionProbability;
}
