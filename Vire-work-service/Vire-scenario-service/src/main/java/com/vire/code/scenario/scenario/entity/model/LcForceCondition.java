package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("LC_FORCE_CONDITION")
public class LcForceCondition {

    /**
     * 应用条件ID
     */
    @TableField(value = "ID")
    private Long id;

    /**
     * 载荷挂载ID
     */
    @TableField(value = "PAYLOAD_MOUNTED_ID")
    private Long PayloadMountedId;

    /**
     * 载荷能力ID
     */
    @TableField(value = "PAYLOAD_CAPACITY_ID")
    private Long PayloadCapacityId;

    /**
     * 侦察目标高度
     */
    @TableField(value = "TARGET_ALTITUDE")
    private String targetAltitude;

    /**
     * 目标显隐状态
     */
    @TableField(value = "TARGET_VISIBILITY_STATE")
    private String targetVisibilityState;

    /**
     * 目标大小
     */
    @TableField(value = "TARGET_SIZE")
    private String targetSize;

    /**
     * 目标类型
     */
    @TableField(value = "TARGET_TYPE")
    private String targetType;
    /**
     * 目标描述
     */
    @TableField(value = "TARGET_DESC")
    private String targetDesc;
    /**
     * 目标频段
     */
    @TableField(value = "TARGET_PD")
    private String targetPd;


}
