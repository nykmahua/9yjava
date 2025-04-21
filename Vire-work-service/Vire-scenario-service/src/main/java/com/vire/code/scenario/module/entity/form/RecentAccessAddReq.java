package com.vire.code.scenario.module.entity.form;

/**
 * @author liaojc
 * @date 2024/8/28 18:55
 */
public class RecentAccessAddReq {
    private Long userId;
    private Long moduleId;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getModuleId() {
        return moduleId;
    }

    public RecentAccessAddReq setModuleId(Long moduleId) {
        this.moduleId = moduleId;
        return this;
    }
}
