package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import java.util.ArrayList;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/5 13:55
 */
@Data
public class AddPlatOrTypeComponentPara {
    @ApiModelProperty(value = "想定编辑id", required = true)
    @NotBlank(message = "想定编辑id不能为空")
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;

    @ApiModelProperty("平台名称")
    private String platName;
    @ApiModelProperty("平台类型名称")
    private String platTypeName;
    @ApiModelProperty("组件")
    @Valid
    private Component component;

    @Data
    @ApiModel("AddPlatOrTypeComponentPara-Component")
    public static class Component {
        @ApiModelProperty("组件名称")
        private String componentName;
        @ApiModelProperty("组件类型")
        private String componentType;
        @ApiModelProperty("组件类型名称")
        private String componentTypeName;
        @ApiModelProperty("内部连接组件名称")
        private List<String> internalLinkComponentName = new ArrayList<>();
    }

}
