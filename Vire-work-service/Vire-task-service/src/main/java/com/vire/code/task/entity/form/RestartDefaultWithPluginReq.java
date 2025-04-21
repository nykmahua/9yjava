package com.vire.code.task.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2025/2/18 14:27
 */
@Data
public class RestartDefaultWithPluginReq {
    @ApiModelProperty(value = "开启插件id列表", required = false)
    private List<Long> enablePluginIds = new ArrayList<>();

    @ApiModelProperty(value = "关闭插件id列表", required = false)
    private List<Long> disablePluginIds = new ArrayList<>();

}
