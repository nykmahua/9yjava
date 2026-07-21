package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import io.swagger.annotations.ApiModelProperty;
import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * <p>
 * 想定-链路设置表删除请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-07-20 15:18:48
 */
@Data
@ApiModel(value = "ScenarioLinkInfoDeleteRequest", description = "想定-链路设置表删除请求")
public class ScenarioLinkInfoDeleteRequest {

    @ApiModelProperty(value = "ID")
    @NotEmpty(message = "ID不能为空")
    private List<Long> idList;
}
