package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DataCollectIndexVo {

    @ApiModelProperty(value = "名称")
    private String name;

    @ApiModelProperty(value = "显示名称")
    private String displayName;

    @ApiModelProperty(value = "是否启用")
    private boolean enabled;

}
