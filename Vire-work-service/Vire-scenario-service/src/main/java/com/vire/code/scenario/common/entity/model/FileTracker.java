package com.vire.code.scenario.common.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


@TableName(value = "FILE_TRACKER")
@Data
public class FileTracker {

    /**
     * 主键
     */
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 路径
     */
    @TableField(value = "PATH")
    private String path;

    /**
     * 类型
     */
    @TableField(value = "TYPE")
    private Integer type;

    /**
     * 业务ID
     */
    @TableField(value = "BUSINESS_ID")
    private Long businessId;

    /**
     * 是否删除
     */
    @TableField(value = "DELETED")
    private boolean deleted;

}