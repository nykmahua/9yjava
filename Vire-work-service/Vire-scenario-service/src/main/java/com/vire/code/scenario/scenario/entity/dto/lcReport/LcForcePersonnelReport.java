package com.vire.code.scenario.scenario.entity.dto.lcReport;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

@Data
public class LcForcePersonnelReport {

    /**
     * 人员编制ID
     */
    @ExcelProperty(value = "人员编制ID", index = 0)
    @ColumnWidth(value = 20)
    private String id;

    /**
     * 编制人数
     */
    @ExcelProperty(value = "编制人数", index = 1)
    @ColumnWidth(value = 20)
    private String personnelCount;

    /**
     * 实有人数
     */
    @ExcelProperty(value = "实有人数", index = 2)
    @ColumnWidth(value = 20)
    private String currentlyCount;

    /**
     * 侦查情报业务人数
     */
    @ExcelProperty(value = "侦查情报业务人数", index = 3)
    @ColumnWidth(value = 20)
    private String intelligenceCount;
}
