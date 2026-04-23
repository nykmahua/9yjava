package com.vire.code.scenario.plugin.entity.form.market;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
public class PluginMarketAddForm {

    @NotEmpty(message = "插件不能为空")
    private List<@Valid PluginMarketAddInfoForm> pluginMarketAddInfoFormList;

    @Data
    public static class PluginMarketAddInfoForm {

        @ApiModelProperty(value = "插件类型")
        @NotBlank(message = "插件类型不能为空")
        private String pluginType;

        @ApiModelProperty(value = "名称")
        @NotBlank(message = "名称不能为空")
        private String name;

        @ApiModelProperty(value = "标识符")
//        @NotBlank(message = "标识符不能为空")
        private String sign;

        @ApiModelProperty(value = "图标")
//        @NotBlank(message = "图标不能为空")
        private String icon;

        @ApiModelProperty(value = "描述")
        private String description;
    }
}
