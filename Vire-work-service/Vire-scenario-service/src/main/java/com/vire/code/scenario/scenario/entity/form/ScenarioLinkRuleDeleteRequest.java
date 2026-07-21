package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * <p>
 * 链路规则表删除请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-07-20 19:50:38
 */
@Data
@ApiModel(value = "ScenarioLinkRuleDeleteRequest", description = "链路规则表删除请求")
public class ScenarioLinkRuleDeleteRequest {

    @ApiModelProperty(value = "ID")
    @NotEmpty(message = "ID不能为空")
    private List<Long> idList;
}
