package com.vire.code.user.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.util.Date;

/**
 * @author liaojc
 * @date 2024/8/27 17:16
 */
@TableName(value = "U_USER_OPER_LOG")
public class UserOperLog {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField(value = "USER_ID")
    private Long userId;

    @TableField(value = "ACTION")
    private String action;

    @TableField(value = "EVENT")
    private String event;

    @TableField(value = "LOG_TIME")
    private Date logTime;

    @TableField("SCENARIO_NAME")
    private String scenarioName;

    public String getScenarioName() {
        return scenarioName;
    }

    public void setScenarioName(String scenarioName) {
        this.scenarioName = scenarioName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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

    public Date getLogTime() {
        return logTime;
    }

    public void setLogTime(Date logTime) {
        this.logTime = logTime;
    }
}
