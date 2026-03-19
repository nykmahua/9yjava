package com.vire.code.behavior.entity.form.v2.behavior.link;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 行为与节点关联表创建请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-16 16:30:30
 */
@Data
@ApiModel(value = "BehaviorNodeLinkSaveRequest", description = "行为与节点关联表创建请求")
public class BehaviorNodeLinkSaveRequest {

    @ApiModelProperty(value = "行为ID")
    private Long behaviorId;

    @ApiModelProperty(value = "保存数据")
    private String behaviorJSON;

}
