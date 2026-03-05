package com.vire.code.scenario.core.entity.vo.scenario.network;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 想定网络配置表InfoVO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-03-03 10:42:19
 */
@Data
@ApiModel(value = "ScenarioNetworkConfigInfoVO", description = "想定网络配置表InfoVO")
public class ScenarioNetworkConfigInfoVO {

    /**
     * ID
     */
    @ApiModelProperty("ID")
    private Long id;

    /**
     * 网络名称
     */
    @ApiModelProperty("网络名称")
    private String networkName;

    /**
     * 网络类型
     */
    @ApiModelProperty("网络类型")
    private String networkType;
}
