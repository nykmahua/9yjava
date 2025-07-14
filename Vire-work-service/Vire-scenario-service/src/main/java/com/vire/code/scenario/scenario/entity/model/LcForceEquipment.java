package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

@Data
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
     * 部队装备名称
     */
    @TableField(value = "EQUIPMENT_NAME")
    private String equipmentName;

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

    public LcForceEquipment(Long id, Long forceId, String equipmentName, String equipmentCount, String currentlyCount, String usableCount) {
        this.id = id;
        this.forceId = forceId;
        this.equipmentName = equipmentName;
        this.equipmentCount = equipmentCount;
        this.currentlyCount = currentlyCount;
        this.usableCount = usableCount;
    }
}
