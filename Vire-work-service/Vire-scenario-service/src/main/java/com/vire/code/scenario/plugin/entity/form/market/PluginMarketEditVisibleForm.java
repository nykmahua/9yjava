package com.vire.code.scenario.plugin.entity.form.market;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class PluginMarketEditVisibleForm {

    @ApiModelProperty(value = "修改集合")
    @NotEmpty(message = "修改数据不能为空")
    private List<@Valid PluginMarketForm> pluginMarketList;

    @Data
    public static class PluginMarketForm {

        @ApiModelProperty(value = "ID")
        @NotNull(message = "ID不能为空")
        private Long id;

        @ApiModelProperty(value = "是否显示")
        @NotBlank(message = "是否显示不能为空")
        private String isVisible;

        @ApiModelProperty(value = "排序")
        private Integer sort;

    }
}
