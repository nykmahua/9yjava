package com.vire.code.behavior.entity.form.v2.node.library;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 节点库查询请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-09 17:19:47
 */
@Data
@ApiModel(value = "NodeLibrarySearchRequest", description = "节点库查询请求")
public class NodeLibrarySearchRequest {

    @ApiModelProperty(value = "关键字")
    private String keyword;
}
