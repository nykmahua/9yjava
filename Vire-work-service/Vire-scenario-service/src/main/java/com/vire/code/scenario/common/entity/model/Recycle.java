package com.vire.code.scenario.common.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * @author luohuanran@vire.cn
 * @date 2024/10/10 11:07
 */
@Data
@TableName(value = "RECYCLE")
public class Recycle {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField(value = "SOURCE_ID")
    private Long sourceId;

    /**
     * 操作记录进入回收站的用户ID
     */
    @TableField(value = "USER_ID")
    private Long userId;

    /**
     * 删除时间
     */
    @TableField(value = "DELETED_TIME")
    private Date deletedTime;

    /**
     * 0想定, 1模型, 2案例, 3回放记录, 4指标体系, 5三维模型, 6二维图片, 7任务
     */
    @TableField(value = "TYPE")
    private Integer type;
}
