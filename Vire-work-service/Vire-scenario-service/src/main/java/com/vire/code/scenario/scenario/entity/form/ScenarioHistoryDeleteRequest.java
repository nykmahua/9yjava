package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * <p>
 * 想定历史表删除请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-05-08 11:30:48
 */
@Data
@ApiModel(value = "SxdScenarioHistoryDeleteRequest", description = "想定历史表删除请求")
public class ScenarioHistoryDeleteRequest {

    @ApiModelProperty(value = "ID")
    @NotEmpty(message = "ID不能为空")
    private List<Long> idList;
}
