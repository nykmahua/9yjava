package com.vire.code.behavior.entity.form.v2.behavior.group;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * <p>
 * 行为组创建请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-09 17:19:47
 */
@Data
@ApiModel(value = "BehaviorGroupSaveRequest", description = "行为组创建请求")
public class BehaviorGroupSaveRequest {

    @ApiModelProperty(value = "行为组名称", required = true)
    @NotBlank(message = "行为组名称不能为空")
    private String name;
}
