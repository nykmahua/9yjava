package com.vire.code.behavior.entity.form.v2.behavior.library;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * <p>
 * 行为库参数表删除请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-05-06 17:03:34
 */
@Data
@ApiModel(value = "BehaviorLibraryParamDeleteRequest", description = "行为库参数表删除请求")
public class BehaviorParamDeleteRequest {

    @ApiModelProperty(value = "ID")
    @NotEmpty(message = "ID不能为空")
    private List<Long> idList;
}
