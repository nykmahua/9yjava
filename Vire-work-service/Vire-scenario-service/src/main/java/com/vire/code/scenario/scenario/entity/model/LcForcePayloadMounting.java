package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("LC_FORCE_PAYLOAD_MOUNTING")
public class LcForcePayloadMounting {

    /**
     * 载荷挂载ID
     */
    @TableField(value = "ID")
    private Long id;

    /**
     * 装备ID
     */
    @TableField(value = "MODULE_ID")
    private Long moduleId;

    /**
     * 载荷挂载类型
     */
    @TableField(value = "PAYLOAD_MOUNTED_TYPE")
    private String payloadMountingType;

    /**
     * 载荷挂载名称
     */
    @TableField(value = "PAYLOAD_MOUNTED_Name")
    private String payloadMountingName;

    /**
     * 条件Id
     */
    @TableField(value = "CONDITION_ID")
    private Long conditionId;

}
