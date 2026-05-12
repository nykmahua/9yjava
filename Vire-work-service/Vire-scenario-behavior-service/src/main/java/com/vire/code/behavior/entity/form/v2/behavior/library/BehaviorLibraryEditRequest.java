package com.vire.code.behavior.entity.form.v2.behavior.library;


import com.vire.code.behavior.entity.model.v2.BehaviorParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * <p>
 * 行为库修改请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-09 17:19:47
 */
@Data
@ApiModel(value = "BehaviorLibraryEditRequest", description = "行为库修改请求")
public class BehaviorLibraryEditRequest {

    @ApiModelProperty(value = "ID", required = true)
    @NotNull(message = "ID不能为空")
    private Long id;

    @ApiModelProperty(value = "行为名称", required = true)
    @NotBlank(message = "行为名称不能为空")
    private String behaviorName;

    @ApiModelProperty(value = "行为类型", required = true)
    @NotBlank(message = "行为类型不能为空")
    private String behaviorType;

    @ApiModelProperty(value = "标签", required = false)
    private List<String> tags;

    @ApiModelProperty(value = "行为组ID", required = true)
    @NotNull(message = "行为组ID不能为空")
    private Long groupId;

    @ApiModelProperty(value = "脚本")
    private String script;

    @ApiModelProperty(value = "变量")
    private List<BehaviorParam> variables;

}
