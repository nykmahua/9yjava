package com.vire.code.behavior.entity.form.v2.node.library;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * <p>
 * 节点库删除请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-09 17:19:47
 */
@Data
@ApiModel(value = "NodeLibraryDeleteRequest", description = "节点库删除请求")
public class NodeLibraryDeleteRequest {

    @ApiModelProperty(value = "ID")
    @NotEmpty(message = "ID不能为空")
    private List<Long> idList;
}
