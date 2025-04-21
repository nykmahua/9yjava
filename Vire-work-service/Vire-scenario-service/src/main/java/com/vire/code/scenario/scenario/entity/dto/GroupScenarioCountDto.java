package com.vire.code.scenario.scenario.entity.dto;

/**
 * @author liaojc
 * @date 2024/8/29 10:36
 */
public class GroupScenarioCountDto {

    /**
     * 项目库ID
     */
    private Long groupId;

    /**
     * 项目库下场景数量
     */
    private Integer count;

    public Long getGroupId() {
        return groupId;
    }

    public void setGroupId(Long groupId) {
        this.groupId = groupId;
    }

    public Integer getCount() {
        return count;
    }

    public void setCount(Integer count) {
        this.count = count;
    }
}
