package com.vire.code.scenario.common.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


@TableName(value = "DOWNLOADS_COUNTER")
@Data
public class DownloadsCounter {
    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 下载类型
     */
    @TableField(value = "TYPE")
    private Integer type;

    /**
     * 下载量
     */
    @TableField(value = "COUNT")
    private Integer count;

    /**
     * 业务ID
     */
    @TableField(value = "BUSINESS_ID")
    private Long businessId;
}