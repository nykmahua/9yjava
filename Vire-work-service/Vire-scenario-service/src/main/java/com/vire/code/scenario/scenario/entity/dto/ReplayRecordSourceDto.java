package com.vire.code.scenario.scenario.entity.dto;

/**
 * @author luohuanran@vire.cn
 * @date 2024/9/3 10:19
 */
public class ReplayRecordSourceDto {
    private String sourceId;

    private String name;

    private Integer count;

    public String getSourceId() {
        return sourceId;
    }

    public ReplayRecordSourceDto setSourceId(String sourceId) {
        this.sourceId = sourceId;
        return this;
    }

    public String getName() {
        return name;
    }

    public ReplayRecordSourceDto setName(String name) {
        this.name = name;
        return this;
    }

    public Integer getCount() {
        return count;
    }

    public ReplayRecordSourceDto setCount(Integer count) {
        this.count = count;
        return this;
    }
}
