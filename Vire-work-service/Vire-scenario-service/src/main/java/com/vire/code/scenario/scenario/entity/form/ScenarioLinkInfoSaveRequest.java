package com.vire.code.scenario.scenario.entity.form;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 想定-链路设置表创建请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-07-20 15:18:48
 */
@Data
@ApiModel(value = "ScenarioLinkInfoSaveRequest", description = "想定-链路设置表创建请求")
public class ScenarioLinkInfoSaveRequest {

    @ApiModelProperty(value = "想定ID", required = false)
    private Long scenarioId;

    @ApiModelProperty(value = "链路设置JSON", required = false)
    private String linkInfoJson;

}
