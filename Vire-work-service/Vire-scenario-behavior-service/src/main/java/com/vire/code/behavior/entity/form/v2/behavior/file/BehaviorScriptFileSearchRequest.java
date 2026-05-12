package com.vire.code.behavior.entity.form.v2.behavior.file;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 行为树脚本文件表(未被引用的脚本)查询请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-05-12 10:24:53
 */
@Data
@ApiModel(value = "BehaviorScriptFileSearchRequest", description = "行为树脚本文件表(未被引用的脚本)查询请求")
public class BehaviorScriptFileSearchRequest {

    @ApiModelProperty(value = "关键字")
    private String keyword;
}
