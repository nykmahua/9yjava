package com.vire.code.scenario.core.entity.form.scenario;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @author limeijin@vire.cn
 * @since 2025/2/26 14:36
 */
@Data
public class GoToPlatformPara {
    @ApiModelProperty(value = "想定id", required = true)
    @NotNull(message = "想定id不能为空")
    private Long scenarioId;

    @ApiModelProperty(value = "平台名称", required = true)
    @NotBlank(message = "平台名称不能为空")
    private String platformName;

    @ApiModelProperty(value = "组件名称，为空则跳转至平台", required = false)
    private String componentName;

    private String localPath;
}
