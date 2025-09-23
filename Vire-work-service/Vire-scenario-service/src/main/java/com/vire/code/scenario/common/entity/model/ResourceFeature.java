package com.vire.code.scenario.common.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@TableName(value = "RESOURCE_FEATURE")
@Data
public class ResourceFeature {
    /**
     * 主键
     */
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 类型
     */
    @TableField(value = "TYPE")
    private String type;

    /**
     * 要素数据
     */
    @TableField(value = "DATA")
    private String data;

    /**
     * 图层ID
     */
    @TableField(value = "LAYER_ID")
    private Long layerId;
}