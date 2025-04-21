package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/30 13:44
 */
@Data
@TableName(value = "REPLAY_RECORD_GROUP")
public class ReplayRecordGroup {
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;
    @TableField(value = "NAME")
    private String name;
    @TableField(value = "IS_DELETED")
    private Integer isDeleted;
    @TableField(value = "CREATED_BY", fill = FieldFill.INSERT)
    private Long createdBy;
    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private Date createdTime;
    @TableField(value = "UPDATED_BY", fill = FieldFill.INSERT_UPDATE)
    private Long updatedBy;
    @TableField(value = "UPDATED_TIME", fill = FieldFill.INSERT_UPDATE)
    private Date updatedTime;
}
