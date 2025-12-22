package com.vire.code.scenario.core.entity.form.scenario.platform;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/5 13:55
 */
@Data
public class PlatformComponentAddForm {
    @ApiModelProperty(value = "想定id", required = true)
    @NotBlank(message = "想定id不能为空")
    private Long scenarioId;

    @ApiModelProperty(value = "平台ID")
    private Long platformId;

    @ApiModelProperty("组件")
    @Valid
    private Component component;

    @Data
    @ApiModel("PlatformComponentAddForm-Component")
    public static class Component {

        @ApiModelProperty("组件名称")
        @NotBlank(message = "组件名称不能为空")
        private String componentName;

        @ApiModelProperty("组件类型")
        @NotBlank(message = "组件类型不能为空")
        private String componentType;

        @ApiModelProperty("组件类型名称")
        @NotBlank(message = "组件类型名称不能为空")
        private String componentTypeName;
    }

}
