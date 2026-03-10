package com.vire.code.behavior.entity.form.v2.behavior.library;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 行为库查询请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-09 17:19:47
 */
@Data
@ApiModel(value = "BehaviorLibrarySearchRequest", description = "行为库查询请求")
public class BehaviorLibrarySearchRequest {

    @ApiModelProperty(value = "关键字")
    private String keyword;
}
