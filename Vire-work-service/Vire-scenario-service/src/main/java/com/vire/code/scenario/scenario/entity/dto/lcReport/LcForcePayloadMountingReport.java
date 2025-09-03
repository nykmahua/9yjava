package com.vire.code.scenario.scenario.entity.dto.lcReport;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

@Data
public class LcForcePayloadMountingReport {

    /**
     * 载荷挂载ID
     */
    @ExcelProperty(value = "载荷挂载ID", index = 0)
    @ColumnWidth(value = 20)
    private String id;

    /**
     * 装备ID
     */
    @ExcelProperty(value = "装备ID", index = 1)
    @ColumnWidth(value = 20)
    private String moduleId;

    /**
     * 载荷挂载类型
     */
    @ExcelProperty(value = "载荷挂载类型", index = 2)
    @ColumnWidth(value = 20)
    private String payloadMountingType;

    /**
     * 载荷挂载名称
     */
    @ExcelProperty(value = "载荷挂载名称", index = 3)
    @ColumnWidth(value = 20)
    private String payloadMountingName;

    /**
     * 条件Id
     */
    @ExcelProperty(value = "条件ID", index = 4)
    @ColumnWidth(value = 20)
    private String conditionId;
}
