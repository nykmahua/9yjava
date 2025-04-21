package com.vire.code.task.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2025/2/26 17:48
 */
@Data
public class StartNewServiceWithPluginReq {
    @ApiModelProperty(value = "服务名", required = true)
    @NotBlank(message = "服务名不能为空")
    private String name;
    @ApiModelProperty(value = "插件列表", required = true)
    @NotEmpty(message = "插件列表不能为空")
    private List<Long> pluginIds;
}
