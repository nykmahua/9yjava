package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.*;
import com.vire.code.scenario.scenario.enums.PluginResourceTypeEnum;
import lombok.Data;

import java.time.LocalDateTime;


@Data
@TableName("SXD_PLUGIN_RESOURCE")
public class PluginResource {
    /**
     * 节点id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 文件id
     */
    private Long fileId;

    /**
     * 上传用户id
     */
    private Long userId;

    /**
     * 资源名称
     */
    private String resourceName;

    /**
     * 资源类型
     */
    private PluginResourceTypeEnum resourceType;

    /**
     * 自动加载插件
     */
    private Integer autoLoad;

    /**
     * 备注
     */
    private String mark;

    @TableField(value = "created_time", fill = FieldFill.INSERT)
    private LocalDateTime createdTime;
    @TableField(value = "updated_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;
    @TableField(value = "created_by", fill = FieldFill.INSERT)
    private Long createdBy;
    @TableField(value = "updated_by", fill = FieldFill.INSERT_UPDATE)
    private Long updatedBy;

    private Integer isDelete;

}
