package com.vire.code.behavior.entity.form.v2.behavior.link;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 行为与节点关联表查询请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-16 16:30:30
 */
@Data
@ApiModel(value = "BehaviorNodeLinkSearchRequest", description = "行为与节点关联表查询请求")
public class BehaviorNodeLinkSearchRequest {

    @ApiModelProperty(value = "关键字")
    private String keyword;
}
