package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * @author limeijin@vire.cn
 * @since 2025/5/6 11:11
 */
@Data
public class DeleteUserMetricPara {
    @ApiModelProperty(value = "指标id列表",required = true)
    @NotEmpty(message = "指标id列表不能为空")
    private List<Long> ids;
}
