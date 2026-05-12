package com.vire.code.behavior.entity.form.v2.behavior.file;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 行为树脚本文件表(未被引用的脚本)创建请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-05-12 10:24:53
 */
@Data
@ApiModel(value = "BehaviorScriptFileSaveRequest", description = "行为树脚本文件表(未被引用的脚本)创建请求")
public class BehaviorScriptFileSaveRequest {

    @ApiModelProperty(value = "文件名称", required = true)
    private String name;

    @ApiModelProperty(value = "是否目录(0:是;1:否)", required = true)
    private String direction;

    @ApiModelProperty(value = "脚本")
    private String script;

    @ApiModelProperty(value = "行为ID", required = true)
    private Long behaviorId;

    @ApiModelProperty(value = "父节点ID")
    private Long parentId;
}
