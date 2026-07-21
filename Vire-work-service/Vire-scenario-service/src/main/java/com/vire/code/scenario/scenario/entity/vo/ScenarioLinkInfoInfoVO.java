package com.vire.code.scenario.scenario.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;



import lombok.Data;

/**
 * <p>
 * 想定-链路设置表InfoVO类
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-07-20 15:18:48
 */
@Data
@ApiModel(value = "ScenarioLinkInfoInfoVO", description = "想定-链路设置表InfoVO")
public class ScenarioLinkInfoInfoVO {

    /**
     * 主键ID
     */
    @ApiModelProperty("主键ID")
    private Long id;

    /**
     * 想定ID
     */
    @ApiModelProperty("想定ID")
    private Long scenarioId;

    /**
     * 链路设置JSON
     */
    @ApiModelProperty("链路设置JSON")
    private String linkInfoJson;

}
