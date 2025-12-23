package com.vire.code.scenario.core.entity.form.scenario.environment;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

@Data
public class ScenarioEnvironmentEditForm {
    @ApiModelProperty(value = "想定id", required = true)
    @NotNull(message = "想定id不能为空")
    private Long scenarioId;

    @ApiModelProperty(value = "参数列表", required = true)
    @NotEmpty(message = "参数列表不能为空")
    @Valid
    private List<NameValueParam> paramList = new ArrayList<>();

    @Data
    @ApiModel("EnvironmentEditForm-NameValueParam")
    public static class NameValueParam {
        @ApiModelProperty(value = "参数名称", required = true)
        @NotBlank(message = "参数名称不能为空")
        private String name;
        @ApiModelProperty(value = "参数值", required = true)
        @NotBlank(message = "参数值不能为空")
        private String value;
    }

}
