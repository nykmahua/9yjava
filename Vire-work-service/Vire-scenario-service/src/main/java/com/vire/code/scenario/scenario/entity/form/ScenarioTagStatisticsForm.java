package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "想定TAG查询Form")
public class ScenarioTagStatisticsForm {

    @ApiModelProperty(value = "搜索条件")
    private String keyword;

    @ApiModelProperty(value = "是否案例库")
    private Integer isCase;

    @ApiModelProperty(value = "组ID")
    private Long groupId;
}
