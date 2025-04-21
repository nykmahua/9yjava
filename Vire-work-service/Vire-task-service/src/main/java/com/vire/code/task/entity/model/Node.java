package com.vire.code.task.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.util.Date;

/**
 * @author luohuanran@vire.cn
 * @date 2024/11/12 9:29
 */
@Data
@TableName(value = "NODE")
public class Node {
    /**
     * 做唯一识别
     */
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField(value = "NAME")
    private String name;

    /**
     * 节点的类型, 仿真运行节点、仿真回放节点
     *
     * @see
     */
    @TableField(value = "TYPE")
    private Integer type;

    /**
     * HTTP请求的端点
     */
    @TableField(value = "HTTP_ENDPOINT")
    private String httpEndpoint;

    /**
     * 节点的当前状态
     *
     * @see com.vire.code.task.enums.NodeStatusEnum
     */
    @TableField(value = "STATUS")
    private Integer status;

    /**
     * 过期时间 s
     */
    @TableField(value = "EXPIRE_TIME")
    private Long expireTime;

    @TableField(value = "DESCRIBED")
    private String described;

    @TableField(value = "CREATED_BY")
    private Long createdBy;

    @TableField(value = "CREATED_TIME", fill = FieldFill.INSERT)
    private Date createdTime;

    @TableField(value = "UPDATED_TIME", fill = FieldFill.INSERT_UPDATE)
    private Date updatedTime;

    @TableField(value = "UID")
    private String uid;
}
