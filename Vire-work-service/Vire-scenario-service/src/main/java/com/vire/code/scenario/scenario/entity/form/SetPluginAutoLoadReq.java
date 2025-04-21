package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2025/2/18 15:00
 */
@Data
public class SetPluginAutoLoadReq {
    @ApiModelProperty(value = "开启插件id列表", required = false)
    private List<Long> enablePluginIds = new ArrayList<>();

    @ApiModelProperty(value = "关闭插件id列表", required = false)
    private List<Long> disablePluginIds = new ArrayList<>();

    @ApiModelProperty(value = "仅更新数据", required = false)
    private boolean onlyUpdateDb = false;
}
