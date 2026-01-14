package com.vire.code.scenario.plugin.entity.vo.market;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class PluginMarketTreeVO {

    @ApiModelProperty(value = "工具名称")
    private String name;

    @ApiModelProperty(value = "插件市场集合")
    private List<PluginMarketVO> pluginMarketList;
}
