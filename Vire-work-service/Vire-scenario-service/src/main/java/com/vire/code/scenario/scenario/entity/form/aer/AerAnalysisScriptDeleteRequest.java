package com.vire.code.scenario.scenario.entity.form.aer;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * <p>
 * AER解析脚本表删除请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-04-29 09:23:15
 */
@Data
@ApiModel(value = "AerAnalysisScriptDeleteRequest", description = "AER解析脚本表删除请求")
public class AerAnalysisScriptDeleteRequest {

    @ApiModelProperty(value = "ID")
    @NotEmpty(message = "ID不能为空")
    private List<Long> idList;
}
