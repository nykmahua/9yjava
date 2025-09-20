package com.vire.code.scenario.common.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@TableName(value = "GLOBAL_CONFIG")
@Data
public class GlobalConfig {
    /**
     * 主键
     */
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 配置项
     */
    @TableField(value = "KEY")
    private String key;

    /**
     * 配置类型
     */
    @TableField(value = "TYPE")
    private String type;

    /**
     * 配置
     */
    @TableField(value = "CONFIG")
    private String config;
}