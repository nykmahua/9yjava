package com.vire.code.evaluate.entity.form;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * <p>
 * 教员评估任务表删除请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-07-23 17:48:45
 */
@Data
@ApiModel(value = "IndicatorSystemTaskDeleteRequest", description = "教员评估任务表删除请求")
public class IndicatorSystemTaskDeleteRequest {

    @ApiModelProperty(value = "ID")
    @NotEmpty(message = "ID不能为空")
    private List<Long> idList;
}
