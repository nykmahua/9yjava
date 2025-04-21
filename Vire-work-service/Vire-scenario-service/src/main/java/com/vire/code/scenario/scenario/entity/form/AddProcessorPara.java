package com.vire.code.scenario.scenario.entity.form;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/24 15:26
 */
@Data
public class AddProcessorPara {
    @NotBlank(message = "想定编辑id不能为空")
    @ApiModelProperty(value = "编辑id", required = true)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String scenarioEditId;

    @ApiModelProperty(value = "平台名称",required = true)
    @NotBlank(message = "平台名称不能为空")
    private String platName;

    @ApiModelProperty(value = "处理器名称",required = true)
    @NotBlank(message = "处理器名称不能为空")
    private String procName;

    @ApiModelProperty(value = "处理器类型名称",required = true)
    @NotBlank(message = "处理器类型名称不能为空")
    private String procTypeName;

}
