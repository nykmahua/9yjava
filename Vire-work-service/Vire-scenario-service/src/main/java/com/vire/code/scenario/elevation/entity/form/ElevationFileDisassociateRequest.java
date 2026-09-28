package com.vire.code.scenario.elevation.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
@ApiModel("高程文件解绑场景参数")
public class ElevationFileDisassociateRequest {

    @NotNull(message = "场景ID不能为空")
    @ApiModelProperty(value = "场景ID", required = true)
    private Long scenarioId;

    @NotBlank(message = "场景编辑ID不能为空")
    @ApiModelProperty(value = "当前打开场景的编辑ID", required = true)
    private String scenarioEditId;
}
