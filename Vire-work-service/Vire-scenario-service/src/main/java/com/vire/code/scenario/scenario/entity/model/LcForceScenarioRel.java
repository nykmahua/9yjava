package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName(value = "LC_FORCE_SCENARIO_REL")
public class LcForceScenarioRel {

    @TableField(value = "FORCE_ID")
    private Long forceId;

    @TableField(value = "SCENARIO_ID")
    private String scenarioId;

    @TableField(value = "NUMBER")
    private Integer number;

    public Long getForceId() {
        return forceId;
    }

    public void setForceId(Long forceId) {
        this.forceId = forceId;
    }

    public String getScenarioId() {
        return scenarioId;
    }

    public void setScenarioId(String scenarioId) {
        this.scenarioId = scenarioId;
    }

    public Integer getNumber() {
        return number;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }
}
