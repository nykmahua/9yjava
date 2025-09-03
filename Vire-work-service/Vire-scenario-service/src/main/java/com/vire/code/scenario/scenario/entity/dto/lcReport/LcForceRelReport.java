package com.vire.code.scenario.scenario.entity.dto.lcReport;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

@Data
public class LcForceRelReport {

    /**
     * 部队力量关系ID
     */
    @ExcelProperty(value = "部队力量关系ID", index = 0)
    @ColumnWidth(value = 20)
    private String id;

    /**
     * 部队装备ID
     */
    @ExcelProperty(value = "部队装备ID", index = 1)
    @ColumnWidth(value = 20)
    private String forceId;

    /**
     * 人员实力ID
     */
    @ExcelProperty(value = "人员实力ID", index = 2)
    @ColumnWidth(value = 20)
    private String personnelId;

    /**
     * 驻地信息ID
     */
    @ExcelProperty(value = "驻地信息ID", index = 3)
    @ColumnWidth(value = 20)
    private String locationId;
}
