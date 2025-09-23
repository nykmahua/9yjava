package com.vire.code.scenario.common.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@TableName(value = "RESOURCE_LAYER_GROUP")
@Data
public class ResourceLayerGroup {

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
     * 父级ID
     */
    @TableField(value = "PARENT_ID")
    private Long parentId;

    /**
     * UUID
     */
    @TableField(value = "UUID")
    private String uuid;

}