package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 脚本函数库查询请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-05-08 09:14:32
 */
@Data
@ApiModel(value = "ScriptFunctionLibrarySearchRequest", description = "脚本函数库查询请求")
public class ScriptFunctionLibrarySearchRequest {

    @ApiModelProperty(value = "关键字")
    private String keyword;
}
