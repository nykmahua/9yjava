package com.vire.code.user.entity.req;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotBlank;

/**
 * @author liaojc
 * @date 2024/8/27 17:24
 */
@ApiModel(value = "用户操作记录信息")
public class UserOperLogAddReq {

    @ApiModelProperty(value = "操作")
    @NotBlank(message = "操作不能为空")
    private String action;

    @ApiModelProperty(value = "事件")
    @NotBlank(message = "事件不能为空")
    private String event;

    @ApiModelProperty(value = "想定名称")
    private String scenarioName;

    public String getScenarioName() {
        return scenarioName;
    }

    public void setScenarioName(String scenarioName) {
        this.scenarioName = scenarioName;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getEvent() {
        return event;
    }

    public void setEvent(String event) {
        this.event = event;
    }
}
