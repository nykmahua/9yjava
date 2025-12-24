package com.vire.code.scenario.core.entity.form.scenario.platform;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.List;


@Data
public class ScenarioPlatformComponentEditForm {

    @ApiModelProperty(value = "想定id", required = true)
    @NotNull(message = "想定ID不能为空")
    private Long scenarioId;

    @ApiModelProperty(value = "平台ID")
    @NotNull(message = "平台ID不能为空")
    private Long platformId;

    @ApiModelProperty(value = "组件ID")
    private Long componentId;

    @ApiModelProperty(value = "属性列表")
    private List<Property> propertyList;

    @Data
    public static class Property {

        @ApiModelProperty(value = "属性ID")
        private Long id;

        @ApiModelProperty(value = "属性值")
        private String value;

        @ApiModelProperty(value = "单位")
        private String unit;

    }
}
