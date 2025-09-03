package com.vire.code.scenario.scenario.entity.dto.lcReport;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

@Data
public class LcForceEquipmentReport {

    /**
     * 部队装备ID
     */
    @ExcelProperty(value = "部队装备ID", index = 0)
    @ColumnWidth(value = 20)
    private String id;

    /**
     * 部队编制ID
     */
    @ExcelProperty(value = "部队编制ID", index = 1)
    @ColumnWidth(value = 20)
    private String forceId;

    /**
     * 装备ID
     */
    @ExcelProperty(value = "装备ID", index = 2)
    @ColumnWidth(value = 20)
    private String moduleId;

    /**
     * 部队装备编制数量
     */
    @ExcelProperty(value = "部队装备编制数量", index = 3)
    @ColumnWidth(value = 20)
    private String equipmentCount;

    /**
     * 部队装备实有数量
     */
    @ExcelProperty(value = "部队装备实有数量", index = 4)
    @ColumnWidth(value = 20)
    private String currentlyCount;

    /**
     * 部队装备堪用数量
     */
    @ExcelProperty(value = "部队装备堪用数量", index = 5)
    @ColumnWidth(value = 20)
    private String usableCount;
}
