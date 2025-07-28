package com.vire.code.scenario.scenario.entity.form;

import com.vire.code.scenario.scenario.entity.dto.ReplayConfig;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ReplayRecordConfigSetRequest {

    @ApiModelProperty(value = "回放记录ID")
    private long id;

    @ApiModelProperty(value = "回放配置")
    private ReplayConfig config;

}
