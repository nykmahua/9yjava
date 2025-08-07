package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("LC_FORCE_EQUIPMENT")
public class LcForceEquipment {

    /**
     * 部队装备ID
     */
    @TableField(value = "ID")
    private Long id;

    /**
     * 部队编制ID
     */
    @TableField(value = "FORCE_ID")
    private Long forceId;

    /**
     * 装备ID
     */
    @TableField(value = "MODULE_ID")
    private Long moduleId;

    /**
     * 部队装备编制数量
     */
    @TableField(value = "EQUIPMENT_COUNT")
    private String equipmentCount;

    /**
     * 部队装备实有数量
     */
    @TableField(value = "CURRENTLY_COUNT")
    private String currentlyCount;

    /**
     * 部队装备堪用数量
     */
    @TableField(value = "USABLE_COUNT")
    private String usableCount;

    public LcForceEquipment() {
    }

    public LcForceEquipment(Long id, Long forceId, Long moduleId, String equipmentCount, String currentlyCount, String usableCount) {
        this.id = id;
        this.forceId = forceId;
        this.moduleId = moduleId;
        this.equipmentCount = equipmentCount;
        this.currentlyCount = currentlyCount;
        this.usableCount = usableCount;
    }
}
