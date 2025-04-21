package com.vire.code.scenario.scenario.entity.form;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/6 15:57
 */
@Data
@ApiModel("设置想定txt的参数")
public class SetStartUpTxtPara {
    @ApiModelProperty(value = "想定id,editCache为false，必传")
    private Long scenarioId;
    @ApiModelProperty(value = "想定编辑id，editCache为true，必传")
    private String scenarioEditId;
    @ApiModelProperty(value = "启动文件", required = true)
    @NotNull(message = "启动文件不能为空")
    private String startUpTxt;
    @ApiModelProperty(value = "是否为编辑缓存", required = false)
    private Boolean editCache = false;
}
