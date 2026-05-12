package com.vire.code.behavior.entity.form.v2.behavior.file;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * <p>
 * 行为树脚本文件表(未被引用的脚本)删除请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-05-12 10:24:53
 */
@Data
@ApiModel(value = "BehaviorScriptFileDeleteRequest", description = "行为树脚本文件表(未被引用的脚本)删除请求")
public class BehaviorScriptFileDeleteRequest {

    @ApiModelProperty(value = "ID")
    @NotEmpty(message = "ID不能为空")
    private List<Long> idList;
}
