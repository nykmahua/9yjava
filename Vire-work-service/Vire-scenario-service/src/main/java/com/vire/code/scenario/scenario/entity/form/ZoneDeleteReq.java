package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@ApiModel(value = "删除区域的请求参数")
@Data
public class ZoneDeleteReq {
    @ApiModelProperty(value = "想定ID", required = false)
    private Long scenarioId;
    @ApiModelProperty(value = "平台名称", required = false)
    private String platformName = "";
    @ApiModelProperty(value = "区域名称", required = true)
    @NotBlank(message = "区域名称不能为空")
    private String zoneName = "";
}
