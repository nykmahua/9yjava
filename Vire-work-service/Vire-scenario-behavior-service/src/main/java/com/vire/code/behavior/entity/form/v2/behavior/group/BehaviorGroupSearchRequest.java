package com.vire.code.behavior.entity.form.v2.behavior.group;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 行为组查询请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-09 17:19:47
 */
@Data
@ApiModel(value = "BehaviorGroupSearchRequest", description = "行为组查询请求")
public class BehaviorGroupSearchRequest {

    @ApiModelProperty(value = "关键字")
    private String keyword;
}
