package com.vire.code.base.feign.entity.vo;

import com.vire.code.entity.vo.BaseQueryVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.time.LocalDateTime;

/**
 * <p>
 * 想定智能体关联表 VO 实体类
 * </p>
 *
 * @author vire.cn
 * @since 2025-03-31 11:07:18
 */
@ApiModel(value = "想定智能体关联表Vo对象", description = "想定智能体关联表")
public class ScenarioIntVo extends BaseQueryVo {

    private Long id;

    /**
     * 想定id
     */
    @ApiModelProperty("想定id")
    private Long scenarioId;

    /**
     * 智能体名称
     */
    @ApiModelProperty("智能体名称")
    private String intName;

    /**
     * 智能体类型
     */
    @ApiModelProperty("智能体类型")
    private String intType;

    /**
     * 智能体关联平台
     */
    @ApiModelProperty("智能体关联平台")
    private String intPlatName;

    /**
     * 智能体输入信息
     */
    @ApiModelProperty("智能体输入信息")
    private String intInputInfo;

    /**
     * 智能体输出信息
     */
    @ApiModelProperty("智能体输出信息")
    private String intOutputInfo;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    public Long getId() {
        return id;
    }

    public ScenarioIntVo setId(Long id) {
        this.id = id;
        return this;
    }

    public Long getScenarioId() {
        return scenarioId;
    }

    public ScenarioIntVo setScenarioId(Long scenarioId) {
        this.scenarioId = scenarioId;
        return this;
    }

    public String getIntName() {
        return intName;
    }

    public ScenarioIntVo setIntName(String intName) {
        this.intName = intName;
        return this;
    }

    public String getIntType() {
        return intType;
    }

    public ScenarioIntVo setIntType(String intType) {
        this.intType = intType;
        return this;
    }

    public String getIntPlatName() {
        return intPlatName;
    }

    public ScenarioIntVo setIntPlatName(String intPlatName) {
        this.intPlatName = intPlatName;
        return this;
    }

    public String getIntInputInfo() {
        return intInputInfo;
    }

    public ScenarioIntVo setIntInputInfo(String intInputInfo) {
        this.intInputInfo = intInputInfo;
        return this;
    }

    public String getIntOutputInfo() {
        return intOutputInfo;
    }

    public ScenarioIntVo setIntOutputInfo(String intOutputInfo) {
        this.intOutputInfo = intOutputInfo;
        return this;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public ScenarioIntVo setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
        return this;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public ScenarioIntVo setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
        return this;
    }

    @Override
    public String toString() {
        return "ScenarioInt{" +
            "id = " + id +
            ", scenarioId = " + scenarioId +
            ", intName = " + intName +
            ", intType = " + intType +
            ", intPlatName = " + intPlatName +
            ", intInputInfo = " + intInputInfo +
            ", intOutputInfo = " + intOutputInfo +
            ", createTime = " + createTime +
            ", updateTime = " + updateTime +
        "}";
    }
}
