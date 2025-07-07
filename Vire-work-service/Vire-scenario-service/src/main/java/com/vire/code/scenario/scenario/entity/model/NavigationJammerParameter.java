package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 想定中导航干扰数据参数
 */
@Data
@TableName(value = "SXD_NAVIGATION_JAMMER_PARAMETER")
public class NavigationJammerParameter {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;
    @TableField(value = "SCENARIO_ID")
    private Long scenarioId;
    @TableField(value = "SCENARIO_EDIT_ID")
    private String scenarioEditId;

    /**
     * 平台名称
     */
    @TableField(value = "PLATFORM_NAME")
    private String platformName;
    /**
     * 平台对应的参数数据
     */
    @TableField(value = "DATA")
    private String data;

    /**
     * 创建时间
     */
    @TableField(value = "created_time", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    @TableField(value = "updated_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    /**
     * 创建人
     */
    @TableField(value = "created_by", fill = FieldFill.INSERT)
    private String createdBy;

    /**
     * 更新人
     */
    @TableField(value = "updated_by", fill = FieldFill.INSERT_UPDATE)
    private String updatedBy;

}
