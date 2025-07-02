package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@ApiModel(value = "编辑全局图层配置请求")
@Data
public class EditGlobalLayerConfigPara {
    @ApiModelProperty(value = "主键", required = true)
    @NotNull(message = "编辑ID不可为空")
    private Long id;
    @ApiModelProperty(value = "名称", required = true)
    @NotBlank(message = "名称不可为空")
    private String name;
    @ApiModelProperty(value = "是否启用")
    private boolean enabled;
    @ApiModelProperty(value = "配置(json字符串)")
    private String configJson;
}
