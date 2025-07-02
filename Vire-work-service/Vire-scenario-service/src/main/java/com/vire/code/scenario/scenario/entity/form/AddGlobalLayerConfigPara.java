package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@ApiModel(value = "新增全局图层配置请求")
@Data
public class AddGlobalLayerConfigPara {
    @ApiModelProperty(value = "名称")
    @NotBlank(message = "名称不可为空")
    private String name;
    @ApiModelProperty(value = "是否启用")
    private boolean enabled;
    @ApiModelProperty(value = "配置(json字符串)")
    private String configJson;
}
