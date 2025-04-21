package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2025/2/17 13:40
 */
@Data
public class StartWithPluginReq {
    @ApiModelProperty(value = "插件id列表", required = true)
    @NotEmpty(message = "插件id不能为空")
    private List<Long> pluginIds;
}
