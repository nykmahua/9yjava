package com.vire.code.user.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.user.constants.TokenStatusConstant;
import lombok.Data;

import java.util.Date;

/**
 * @author luohuanran@vire.cn
 * @date 2024/12/10 17:55
 */
@Data
@TableName(value = "USER_SESSION_LOG")
public class UserSessionLog {
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField(value = "USER_ID")
    private Long userId;

    @TableField(value = "HASH_TOKEN")
    private String hashToken;

    /**
     * 当前token的状态
     *
     * @see TokenStatusConstant
     */
    @TableField(value = "STATUS")
    private Integer status;

    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private Date createdTime;
    @TableField(value = "UPDATED_TIME", fill = FieldFill.INSERT_UPDATE)
    private Date updatedTime;
}
