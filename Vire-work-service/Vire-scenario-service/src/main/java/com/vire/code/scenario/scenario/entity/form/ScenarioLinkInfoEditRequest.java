package com.vire.code.scenario.scenario.entity.form;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * <p>
 * 想定-链路设置表修改请求
 * </p>
 *
 * @author xuek@vire.cn
 * @since 2026-07-20 15:18:48
 */
@Data
@ApiModel(value = "ScenarioLinkInfoEditRequest", description = "想定-链路设置表修改请求")
public class ScenarioLinkInfoEditRequest {

    @ApiModelProperty(value = "主键ID", required = false)
    private Long id;

    @ApiModelProperty(value = "想定ID", required = false)
    private Long scenarioId;

    @ApiModelProperty(value = "链路设置JSON", required = false)
    private String linkInfoJson;

}
