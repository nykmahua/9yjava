package com.vire.code.scenario.core.entity.form.scenario.platform;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class ScenarioPlatformComponentValueAddForm {

    @ApiModelProperty(value = "想定id", required = true)
    @NotNull(message = "想定ID不能为空")
    private Long scenarioId;

    @ApiModelProperty(value = "平台ID")
    @NotNull(message = "平台ID不能为空")
    private Long platformId;

    @ApiModelProperty(value = "组件ID")
    @NotNull(message = "组件ID不能为空")
    private Long componentId;

    @ApiModelProperty(value = "属性列表")
    @NotEmpty(message = "属性为空")
    private List<@Valid Property> propertyList;

    @Data
    public static class Property {

        @ApiModelProperty(value = "属性ID")
        @NotNull(message = "属性ID不能为空")
        private Long id;

        @ApiModelProperty(value = "业务ID")
        private Long businessId;

        @ApiModelProperty(value = "属性值")
        @NotBlank(message = "属性值不能为空")
        private String value;

        @ApiModelProperty(value = "单位")
        private String unit;

    }

}
