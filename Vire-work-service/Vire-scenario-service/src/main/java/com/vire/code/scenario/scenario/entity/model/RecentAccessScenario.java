package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.*;

import java.util.Date;

/**
 * @author liaojc
 * @date 2024/8/28 18:23
 */
@TableName(value = "SXD_RECENT_ACCESS")
public class RecentAccessScenario {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField(value = "SCENARIO_ID")
    private Long scenarioId;

    @TableField(value = "ACCESS_TIME", fill = FieldFill.INSERT_UPDATE)
    private Date accessTime;

    @TableField(value = "ACCESS_BY")
    private Long accessBy;

    @TableField(value = "IS_CASE")
    private Integer isCase;

    public Integer getIsCase() {
        return isCase;
    }

    public RecentAccessScenario setIsCase(Integer isCase) {
        this.isCase = isCase;
        return this;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getScenarioId() {
        return scenarioId;
    }

    public void setScenarioId(Long scenarioId) {
        this.scenarioId = scenarioId;
    }

    public Date getAccessTime() {
        return accessTime;
    }

    public void setAccessTime(Date accessTime) {
        this.accessTime = accessTime;
    }

    public Long getAccessBy() {
        return accessBy;
    }

    public void setAccessBy(Long accessBy) {
        this.accessBy = accessBy;
    }
}
