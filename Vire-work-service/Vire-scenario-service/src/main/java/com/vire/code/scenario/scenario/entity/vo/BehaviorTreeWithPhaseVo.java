package com.vire.code.scenario.scenario.entity.vo;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@ApiModel(value = "带起止时间的行为树信息")
@Data
public class BehaviorTreeWithPhaseVo {

    @ApiModelProperty(value = "方案类型")
    private int schemeType;

    @ApiModelProperty(value = "开机时间")
    private String startTime;

    @ApiModelProperty(value = "关机时间")
    private String endTime;

    @ApiModelProperty(value = "行为树名称(processor名称)")
    private String processorName;

    @ApiModelProperty(value = "平台名称")
    private String platName;

    @ApiModelProperty(value = "标签")
    private String label;

    @ApiModelProperty(value = "行为树的actionJson")
    private String actionJson;

    @ApiModelProperty(value = "行为树JSON")
    private String behaviorJSON;

}
