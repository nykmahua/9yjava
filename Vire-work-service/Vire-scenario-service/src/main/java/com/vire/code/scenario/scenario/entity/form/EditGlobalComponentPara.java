package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/23 15:59
 */
@Data
public class EditGlobalComponentPara {

    @ApiModelProperty(value = "想定编辑id", required = true)
    @NotBlank(message = "想定编辑id不能为空")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;

    @ApiModelProperty("组件名称")
    @NotEmpty(message = "组件名称不能为空")
    private String componentName;

    @Valid
    private List<Param> params = new ArrayList<>();

    @Data
    @ApiModel("EditGlobalComponentPara-Param")
    public static class Param{
        @ApiModelProperty("参数名称")
        @NotEmpty(message = "参数名称不能为空")
        private String paramName;
        @ApiModelProperty("参数值")
        @NotNull(message = "参数值不能为null")
        private String value;
    }

}
