package com.vire.code.scenario.scenario.entity.dto.lcImport;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.vire.code.base.annotation.ExcelTitle;
import lombok.Data;

@Data
public class LcForcePayloadMountingImport {

    /**
     * 载荷挂载ID
     */
    @ExcelTitle(column = 0, name = "载荷挂载ID")
    private Long id;

    /**
     * 装备ID
     */
    @ExcelTitle(column = 1, name = "装备ID")
    private Long moduleId;

    /**
     * 载荷挂载类型
     */
    @ExcelTitle(column = 2, name = "载荷挂载类型")
    private String payloadMountingType;

    /**
     * 载荷挂载名称
     */
    @ExcelTitle(column = 3, name = "载荷挂载名称")
    private String payloadMountingName;

    /**
     * 条件Id
     */
    @ExcelTitle(column = 4, name = "条件ID")
    private Long conditionId;
}
