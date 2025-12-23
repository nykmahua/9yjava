package com.vire.code.scenario.core.entity.form.scenario.platform;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

@Data
public class ScenarioEditPlatformParamForm {

    @ApiModelProperty("想定ID")
    @NotNull(message = "想定ID不能为空")
    private Long scenarioId;

    @ApiModelProperty("平台ID")
    @NotNull(message = "平台ID不能为空")
    private Long platformId;

    @ApiModelProperty("参数")
    @Valid
    private List<Param> params = new ArrayList<>();

    @Data
    @ApiModel("ScenarioEditPlatformParamForm-Param")
    public static class Param {

        @ApiModelProperty("参数名称")
        @NotBlank(message = "参数名称不能为空")
        private String paramName;

        @ApiModelProperty("参数值")
        @NotBlank(message = "参数值不能为null")
        private String value;
    }

}
