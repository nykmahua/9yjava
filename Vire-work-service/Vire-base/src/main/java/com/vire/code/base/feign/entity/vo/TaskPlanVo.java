package com.vire.code.base.feign.entity.vo;

import com.vire.code.entity.vo.BaseQueryVo;
import io.swagger.annotations.ApiModel;

/**
 * <p>
 * 想定任务规划表 VO 实体类
 * </p>
 *
 * @author vire.cn
 * @since 2025-03-18 19:33:35
 */
@ApiModel(value = "想定任务规划表Vo对象", description = "想定任务规划表")
public class TaskPlanVo extends BaseQueryVo {

    private Long id;

    private Long scenarioId;

    private String taskName;

    private Integer startTime;

    private Integer endTime;

    private String taskObject;

    private String taskTarget;

    /**
     * 使用武器
     */
    private String weapons;

    /**
     * 发射数量
     */
    private Integer emissionNum;

    /**
     * 行动
     */
    private String action;

    /**
     * 要求
     */
    private String askFor;


    public String getWeapons() {
        return weapons;
    }

    public void setWeapons(String weapons) {
        this.weapons = weapons;
    }

    public Integer getEmissionNum() {
        return emissionNum;
    }

    public void setEmissionNum(Integer emissionNum) {
        this.emissionNum = emissionNum;
    }

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getAskFor() {
        return askFor;
    }

    public void setAskFor(String askFor) {
        this.askFor = askFor;
    }

    public Long getId() {
        return id;
    }

    public TaskPlanVo setId(Long id) {
        this.id = id;
        return this;
    }

    public Long getScenarioId() {
        return scenarioId;
    }

    public TaskPlanVo setScenarioId(Long scenarioId) {
        this.scenarioId = scenarioId;
        return this;
    }

    public String getTaskName() {
        return taskName;
    }

    public TaskPlanVo setTaskName(String taskName) {
        this.taskName = taskName;
        return this;
    }

    public Integer getStartTime() {
        return startTime;
    }

    public TaskPlanVo setStartTime(Integer startTime) {
        this.startTime = startTime;
        return this;
    }

    public Integer getEndTime() {
        return endTime;
    }

    public TaskPlanVo setEndTime(Integer endTime) {
        this.endTime = endTime;
        return this;
    }

    public String getTaskObject() {
        return taskObject;
    }

    public TaskPlanVo setTaskObject(String taskObject) {
        this.taskObject = taskObject;
        return this;
    }

    public String getTaskTarget() {
        return taskTarget;
    }

    public TaskPlanVo setTaskTarget(String taskTarget) {
        this.taskTarget = taskTarget;
        return this;
    }

    @Override
    public String toString() {
        return "TaskPlan{" +
            "id = " + id +
            ", scenarioId = " + scenarioId +
            ", taskName = " + taskName +
            ", startTime = " + startTime +
            ", endTime = " + endTime +
            ", taskObject = " + taskObject +
            ", taskTarget = " + taskTarget +
        "}";
    }
}
