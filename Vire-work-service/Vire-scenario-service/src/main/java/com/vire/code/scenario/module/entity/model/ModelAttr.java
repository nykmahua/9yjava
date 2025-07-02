package com.vire.code.scenario.module.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vire.code.scenario.common.typehandlers.ListTypeHandler;
import lombok.Data;

import java.util.List;

@Data
@TableName(value = "MODEL_ATTR", autoResultMap = true)
public class ModelAttr {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField(value = "NAME")
    private String name;

    @Deprecated
    @TableField(value = "LEVEL")
    private String level;

    @TableField(value = "BELONG_TO")
    private String belongTo;

    @TableField(value = "FINAL_BELONG_TO")
    private String finalBelongTo;

    @TableField(value = "TYPE")
    private String type;

    @TableField(value = "UNIT")
    private String unit;

    @TableField(value = "MIN_VALUE")
    private String minValue;

    @TableField(value = "MAX_VALUE")
    private String maxValue;

    @TableField(value = "TYPICAL_VALUES", typeHandler = ListTypeHandler.class)
    private List<String> typicalValues;

}
