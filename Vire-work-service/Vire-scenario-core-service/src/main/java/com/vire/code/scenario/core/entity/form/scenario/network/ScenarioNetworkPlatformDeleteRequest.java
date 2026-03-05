package com.vire.code.scenario.core.entity.form.scenario.network;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

/**
 * <p>
 * 想定网络平台设备表删除请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-03 10:42:20
 */
@Data
@ApiModel(value = "ScenarioNetworkPlatformDeleteRequest", description = "想定网络平台设备表删除请求")
public class ScenarioNetworkPlatformDeleteRequest {

    @ApiModelProperty(value = "ID")
    @NotEmpty(message = "ID不能为空")
    private List<Long> idList;
}
