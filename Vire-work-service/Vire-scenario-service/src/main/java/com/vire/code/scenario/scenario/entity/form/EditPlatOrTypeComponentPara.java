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
 * @since 2024/12/11 19:28
 */
@Data
@ApiModel("EditPlatOrTypeComponentPara")
public class EditPlatOrTypeComponentPara {
    @NotBlank(message = "想定编辑id不能为空")
    @ApiModelProperty(value = "编辑id", required = true)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;

    @ApiModelProperty("平台名称")
    private String platName;

    @ApiModelProperty("平台类型名称")
    private String platTypeName;

    @ApiModelProperty(value = "组件信息", required = true)
    @Valid
    private Component component;

    @Data
    @ApiModel("EditPlatOrTypeComponentPara-Component")
    public static class Component {
        @ApiModelProperty(value = "组件名称", required = true)
        @NotEmpty(message = "参数名称不能为空")
        private String componentName;

        @ApiModelProperty(value = "组件类型", required = true)
        @NotEmpty(message = "组件类型不能为空")
        private String componentType;

        @ApiModelProperty(value = "组件类型名称", required = true)
        @NotEmpty(message = "组件类型名称不能为空")
        private String componentTypeName;

        @ApiModelProperty("参数列表")
        @Valid
        private List<Param> paramList = new ArrayList<>();

    }

    @Data
    @ApiModel("EditPlatOrTypeComponentPara-Component-Param")
    public static class Param {
        @ApiModelProperty(value = "参数名称", required = true)
        @NotEmpty(message = "参数名称不能为空")
        private String name;

        @ApiModelProperty(value = "参数值", required = true)
        @NotNull(message = "参数值不能为null")
        private String value;
    }

}
