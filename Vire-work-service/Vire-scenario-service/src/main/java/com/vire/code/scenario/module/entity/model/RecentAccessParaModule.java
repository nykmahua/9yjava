package com.vire.code.scenario.module.entity.model;

import com.baomidou.mybatisplus.annotation.*;

import java.util.Date;

/**
 * @author liaojc
 * @date 2024/8/28 18:23
 */
@TableName(value = "EP_RECENT_ACCESS")
public class RecentAccessParaModule {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * PARA_MODULE表ID
     */
    @TableField(value = "MODULE_ID")
    private Long moduleId;

    @TableField(value = "ACCESS_TIME", fill = FieldFill.INSERT_UPDATE)
    private Date accessTime;

    @TableField(value = "ACCESS_BY")
    private Long accessBy;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getModuleId() {
        return moduleId;
    }

    public RecentAccessParaModule setModuleId(Long moduleId) {
        this.moduleId = moduleId;
        return this;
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
