package com.vire.code.scenario.core.entity.form.scenario.network;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * <p>
 * 想定网络配置表删除请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-03 10:42:19
 */
@Data
@ApiModel(value = "ScenarioNetworkConfigDeleteRequest", description = "想定网络配置表删除请求")
public class ScenarioNetworkConfigDeleteRequest {

    @ApiModelProperty(value = "ID")
    @NotEmpty(message = "ID不能为空")
    private List<Long> idList;
}
