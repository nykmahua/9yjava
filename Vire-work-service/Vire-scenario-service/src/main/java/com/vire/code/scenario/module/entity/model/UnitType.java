package com.vire.code.scenario.module.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vire.code.scenario.module.entity.model.json.Unit;
import com.vire.code.scenario.module.entity.model.typehandler.UnitTypeHandler;
import lombok.Data;

import java.util.List;

@TableName(value = "MM_UNIT_TYPE", autoResultMap = true)
@Data
public class UnitType {
    /**
     * 主键
     */
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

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

    /**
     * 精度
     */
    @TableField(value = "PRECISION")
    private Integer precision;

    /**
     * 单位列表(JSON)
     */
    @TableField(value = "UNITS", typeHandler = UnitTypeHandler.class)
    private List<Unit> units;
}