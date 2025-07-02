package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author limeijin@vire.cn
 * @since 2024/12/10 19:17
 */
@Data
public class ScenarioSaveAsReq {
    @ApiModelProperty(value = "目标想定，isEdit=false时，必传")
    private Long scenarioId;

    @ApiModelProperty("想定编辑id，isEdit=true时，必传")
    private String scenarioEditId;

    @ApiModelProperty("是否是正在编辑的想定,默认false")
    private boolean isEdit = false;

    @ApiModelProperty(value = "保存的想定分组", required = true)
    @NotNull(message = "toGroupId不能为空")
    private Long toGroupId;

    @ApiModelProperty("想定新名称")
    private String newScenarioName;

    @ApiModelProperty("想定新描述")
    private String newDescribed;
}
