package com.vire.code.scenario.scenario.entity.dto.lcImport;

import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.vire.code.base.annotation.ExcelTitle;
import lombok.Data;

@Data
public class LcForceEquipmentImport {

    /**
     * 部队装备ID
     */
    @ExcelTitle(column = 0, name = "部队装备ID")
    private String id;

    /**
     * 部队编制ID
     */
    @ExcelTitle(column = 1, name = "部队编制ID")
    private String forceId;

    /**
     * 装备ID
     */
    @ExcelTitle(column = 2, name = "装备ID")
    private String moduleId;

    /**
     * 部队装备编制数量
     */
    @ExcelTitle(column = 3, name = "部队装备编制数量")
    private String equipmentCount;

    /**
     * 部队装备实有数量
     */
    @ExcelTitle(column = 4, name = "部队装备实有数量")
    private String currentlyCount;

    /**
     * 部队装备堪用数量
     */
    @ExcelTitle(column = 5, name = "部队装备堪用数量")
    @ColumnWidth(value = 20)
    private String usableCount;
}
