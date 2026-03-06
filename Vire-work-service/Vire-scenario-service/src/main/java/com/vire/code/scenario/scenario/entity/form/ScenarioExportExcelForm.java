package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ScenarioExportExcelForm {

    @ApiModelProperty(value = "分组ID")
    private Long groupId;

    @ApiModelProperty(value = "是否案例库;0:否;1:是")
    private Integer isCase;

    @ApiModelProperty(value = "关键字")
    private String keyword;
}
