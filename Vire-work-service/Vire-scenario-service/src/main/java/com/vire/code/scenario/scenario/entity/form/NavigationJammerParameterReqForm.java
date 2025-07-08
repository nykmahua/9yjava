package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@ApiModel(value = "导航干扰数据请求实体")
@Data
public class NavigationJammerParameterReqForm {

    @ApiModelProperty(value = "想定ID")
    @NotNull(message = "想定ID不能为空")
    private Long scenarioId;

    @ApiModelProperty(value = "想定编辑ID")
    private String scenarioEditId;

    @ApiModelProperty(value = "平台名称")
    @NotBlank(message = "平台名称不能为空")
    private String platformName;

}
