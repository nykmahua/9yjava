package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class GetAerItemResp {

    @ApiModelProperty(value = "是否启用回放录制")
    private boolean aer;

}
