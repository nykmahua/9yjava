package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@ApiModel(value = "天线方向图保存Form")
public class AntennaPatternAddForm {

    @ApiModelProperty(value = "模型库ID")
    @NotNull(message = "模型库ID不能为空")
    private Long libraryId;

    @ApiModelProperty(value = "平台类型")
    @NotBlank(message = "平台类型不能为空")
    private String platformType;

    @ApiModelProperty(value = "组件名称")
    @NotBlank(message = "组件名称不能为空")
    private String componentName;

    @ApiModelProperty(value = "最大值")
    private String maximum;

    @ApiModelProperty(value = "最小值")
    private String minimum;

    @ApiModelProperty(value = "间隔")
    private String internal;

    @ApiModelProperty(value = "频率")
    private String frequency;

    @ApiModelProperty(value = "视图比例")
    private String viewRadio;

    @ApiModelProperty(value = "相机视角起始值")
    private String startCameraPerspective;

    @ApiModelProperty(value = "相机视角终止值")
    private String endCameraPerspective;
}
