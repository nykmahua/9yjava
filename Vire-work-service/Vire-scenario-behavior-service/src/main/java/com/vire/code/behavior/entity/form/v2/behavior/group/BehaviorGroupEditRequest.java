package com.vire.code.behavior.entity.form.v2.behavior.group;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * <p>
 * 行为组修改请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-09 17:19:47
 */
@Data
@ApiModel(value = "BehaviorGroupEditRequest", description = "行为组修改请求")
public class BehaviorGroupEditRequest {

    @ApiModelProperty(value = "ID", required = true)
    @NotNull(message = "ID不能为空")
    private Long id;

    @ApiModelProperty(value = "行为组名称", required = true)
    @NotBlank(message = "行为组名称不能为空")
    private String name;
}
