package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * <p>
 * 脚本函数库删除请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-05-08 09:14:32
 */
@Data
@ApiModel(value = "ScriptFunctionLibraryDeleteRequest", description = "脚本函数库删除请求")
public class ScriptFunctionLibraryDeleteRequest {

    @ApiModelProperty(value = "ID")
    @NotEmpty(message = "ID不能为空")
    private List<Long> idList;
}
