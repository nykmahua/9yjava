package com.vire.code.base.feign.entity.vo;

import com.vire.code.entity.vo.BaseQueryVo;
import io.swagger.annotations.ApiModel;

import java.time.LocalDateTime;

/**
 * <p>
 * 想定编组平台管理表 VO 实体类
 * </p>
 *
 * @author vire.cn
 * @since 2025-03-04 17:01:08
 */
@ApiModel(value = "想定编组平台管理表Vo对象", description = "想定编组平台管理表")
public class MarshallingPlatVo extends BaseQueryVo {

    private Long id;

    private Long scenarioId;

    private Long marshallingId;

    private String platName;

    private Long createBy;

    private Long updateBy;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    public Long getId() {
        return id;
    }

    public MarshallingPlatVo setId(Long id) {
        this.id = id;
        return this;
    }

    public Long getScenarioId() {
        return scenarioId;
    }

    public MarshallingPlatVo setScenarioId(Long scenarioId) {
        this.scenarioId = scenarioId;
        return this;
    }

    public Long getMarshallingId() {
        return marshallingId;
    }

    public MarshallingPlatVo setMarshallingId(Long marshallingId) {
        this.marshallingId = marshallingId;
        return this;
    }

    public String getPlatName() {
        return platName;
    }

    public MarshallingPlatVo setPlatName(String platName) {
        this.platName = platName;
        return this;
    }

    public Long getCreateBy() {
        return createBy;
    }

    public MarshallingPlatVo setCreateBy(Long createBy) {
        this.createBy = createBy;
        return this;
    }

    public Long getUpdateBy() {
        return updateBy;
    }

    public MarshallingPlatVo setUpdateBy(Long updateBy) {
        this.updateBy = updateBy;
        return this;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public MarshallingPlatVo setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
        return this;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public MarshallingPlatVo setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
        return this;
    }

    @Override
    public String toString() {
        return "MarshallingPlat{" +
            "id = " + id +
            ", scenarioId = " + scenarioId +
            ", marshallingId = " + marshallingId +
            ", platName = " + platName +
            ", createBy = " + createBy +
            ", updateBy = " + updateBy +
            ", createTime = " + createTime +
            ", updateTime = " + updateTime +
        "}";
    }
}
