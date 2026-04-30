package com.vire.code.scenario.scenario.entity.form.aer;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <p>
 * AER解析脚本表修改请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-04-29 09:23:15
 */
@Data
@ApiModel(value = "AerAnalysisScriptEditRequest", description = "AER解析脚本表修改请求")
public class AerAnalysisScriptEditRequest {

    @ApiModelProperty(value = "ID", required = true)
    @NotNull(message = "ID不能为空")
    private Long id;

    @ApiModelProperty(value = "脚本名称", required = true)
    @NotBlank(message = "脚本名称不能为空")
    private String scriptName;

    @ApiModelProperty(value = "脚本", required = false)
    private String script;

    @ApiModelProperty(value = "描述",required = false)
    private String description;

    @ApiModelProperty(value = "输出格式")
    @NotBlank(message = "输出格式")
    private String outputFormat;

}
