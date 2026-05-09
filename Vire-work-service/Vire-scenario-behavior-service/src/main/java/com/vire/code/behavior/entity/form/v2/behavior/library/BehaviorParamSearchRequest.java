package com.vire.code.behavior.entity.form.v2.behavior.library;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 行为库参数表查询请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-05-06 17:03:34
 */
@Data
@ApiModel(value = "BehaviorLibraryParamSearchRequest", description = "行为库参数表查询请求")
public class BehaviorParamSearchRequest {

    @ApiModelProperty(value = "关键字")
    private String keyword;
}
