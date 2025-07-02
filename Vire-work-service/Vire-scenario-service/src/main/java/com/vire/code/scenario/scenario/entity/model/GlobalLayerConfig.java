package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName(value = "GLOBAL_LAYER_CONFIG", autoResultMap = true)
public class GlobalLayerConfig {
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;
    @TableField(value = "NAME")
    private String name;
    @TableField(value = "ENABLED")
    private boolean enabled;
    @TableField(value = "CONFIG_JSON")
    private String configJson;
}
