package com.vire.code.scenario.module.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@TableName(value ="MM_PLAT_COMPONENT")
@Data
public class PlatComponent {
    /**
     * 主键
     */
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 全局标识符
     */
    @TableField(value = "UUID")
    private String uuid;

    /**
     * 平台类型ID
     */
    @TableField(value = "PLAT_TYPE_ID")
    private Long platTypeId;

    /**
     * 平台类型全局唯一标识符
     */
    @TableField(value = "PLAT_TYPE_UUID")
    private String platTypeUuid;

    /**
     * 组件ID
     */
    @TableField(value = "COMPONENT_ID")
    private Long componentId;

    /**
     * 组件全局唯一标识符
     */
    @TableField(value = "COMPONENT_UUID")
    private String componentUuid;

    /**
     * 名称
     */
    @TableField(value = "NAME")
    private String name;

    /**
     * 显示名称
     */
    @TableField(value = "DISPLAY_NAME")
    private String displayName;
}