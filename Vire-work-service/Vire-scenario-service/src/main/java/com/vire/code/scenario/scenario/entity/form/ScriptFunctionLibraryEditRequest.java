package com.vire.code.scenario.scenario.entity.form;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 脚本函数库修改请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-05-08 09:14:32
 */
@Data
@ApiModel(value = "ScriptFunctionLibraryEditRequest", description = "脚本函数库修改请求")
public class ScriptFunctionLibraryEditRequest {

    @ApiModelProperty(value = "ID", required = true)
    private Long id;

    @ApiModelProperty(value = "脚本名称", required = true)
    private String name;

    @ApiModelProperty(value = "描述", required = false)
    private String description;

    @ApiModelProperty(value = "脚本内容",required = true)
    private String scriptContent;

}
