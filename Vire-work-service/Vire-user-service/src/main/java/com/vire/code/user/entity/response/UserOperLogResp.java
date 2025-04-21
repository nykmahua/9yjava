package com.vire.code.user.entity.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.util.Date;

/**
 * @author liaojc
 * @date 2024/8/27 17:18
 */
@ApiModel(value = "用户操作记录信息")
public class UserOperLogResp {

    @ApiModelProperty(value = "操作, [登录/进入/xxx]")
    private String action;

    @ApiModelProperty(value = "事件")
    private String event;

    @ApiModelProperty(value = "记录时间 yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date logTime;

    public String getEvent() {
        return event;
    }

    public void setEvent(String event) {
        this.event = event;
    }

    public Date getLogTime() {
        return logTime;
    }

    public void setLogTime(Date logTime) {
        this.logTime = logTime;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }
}
