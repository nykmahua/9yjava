package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class EquivalentPlatformCreateRequest {
    @ApiModelProperty(value = "想定编辑ID", required = true)
    private String scenarioEditId;
    @ApiModelProperty(value = "模型名称", required = false)
    private String name;
    @ApiModelProperty(value = "阵营", required = false)
    private String side;
    @ApiModelProperty(value = "经度", required = true)
    private double longitude;
    @ApiModelProperty(value = "纬度", required = true)
    private double latitude;
    @ApiModelProperty(value = "高度", required = true)
    private double altitude;
    @ApiModelProperty(value = "高度单位", required = true)
    private String altitudeUnit;
    @ApiModelProperty(value = "探测范围", required = true)
    private double detectRange;
    @ApiModelProperty(value = "探测范围单位", required = true)
    private String detectRangeUnit;
    @ApiModelProperty(value = "探测概率", required = true)
    private double detectProbability;
    @ApiModelProperty(value = "探测频率")
    private double detectFrequency;
    @ApiModelProperty(value = "识别概率")
    private double recognitionProbability;

    @ApiModelProperty(value = "频率单位")
    private String frameTimeUnit;
}
