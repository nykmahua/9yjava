package com.vire.code.scenario.scenario.entity.form.aer;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * AER解析脚本表查询请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-04-29 09:23:15
 */
@Data
@ApiModel(value = "AerAnalysisScriptSearchRequest", description = "AER解析脚本表查询请求")
public class AerAnalysisScriptSearchRequest {

    @ApiModelProperty(value = "关键字")
    private String keyword;
}
