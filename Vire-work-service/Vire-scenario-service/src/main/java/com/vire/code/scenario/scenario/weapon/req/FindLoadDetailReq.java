package com.vire.code.scenario.scenario.weapon.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel(value = "查询武器挂载信息")
public class FindLoadDetailReq {
    @ApiModelProperty(value = "平台名称，必填",required = true)
    String platformName;
    @ApiModelProperty(value = "想定名称，必填",required = true)
    String scenarioId;
    @ApiModelProperty(value = "模型库名称，必填",required = true)
    String libraryName;
    @ApiModelProperty(value = "模型库版本，必填",required = true)
    String libraryVersion;
    @ApiModelProperty(value = "平台类型，必填",required = true)
    String platformType;

}
