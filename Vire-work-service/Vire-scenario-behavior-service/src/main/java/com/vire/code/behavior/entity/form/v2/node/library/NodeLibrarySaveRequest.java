package com.vire.code.behavior.entity.form.v2.node.library;


import com.vire.code.behavior.entity.model.v2.BehaviorParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * <p>
 * 节点库创建请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-09 17:19:47
 */
@Data
@ApiModel(value = "NodeLibrarySaveRequest", description = "节点库创建请求")
public class NodeLibrarySaveRequest {

    @ApiModelProperty(value = "节点名称", required = true)
    @NotBlank(message = "节点名称不能为空")
    private String nodeName;

    @ApiModelProperty(value = "节点类型", required = true)
    @NotBlank(message = "节点类型不能为空")
    private String nodeType;

    @ApiModelProperty(value = "标签", required = false)
    private List<String> tags;

    @ApiModelProperty(value = "节点分组ID", required = true)
    @NotNull(message = "节点分组ID不能为空")
    private Long groupId;

    @ApiModelProperty(value = "脚本")
    private String script;

    @ApiModelProperty(value = "节点中文名")
    private String nodeNameCn;

    @ApiModelProperty(value = "变量")
    private List<BehaviorParam> variables;
}
