package com.vire.code.scenario.common.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@TableName(value = "RESOURCE_LAYER")
@Data
public class ResourceLayer {
    /**
     * 主键
     */
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 图层名称
     */
    @TableField(value = "NAME")
    private String name;

    /**
     * GEOJSON
     */
    @TableField(value = "GEOJSON")
    private String geojson;

    /**
     * 组ID
     */
    @TableField(value = "GROUP_ID")
    private Long groupId;

    /**
     * 是否可见
     */
    @TableField(value = "VISIBLE")
    private boolean visible;

    /**
     * uuid
     */
    @TableField(value = "UUID")
    private String uuid;
}