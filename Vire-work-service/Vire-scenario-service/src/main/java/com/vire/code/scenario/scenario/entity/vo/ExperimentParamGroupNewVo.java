package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class ExperimentParamGroupNewVo {

    @ApiModelProperty("分组名称")
    private String groupName;
    @ApiModelProperty("分组类型")
    private String groupType;

    private List<ExperimentParamListVo> children;
}
