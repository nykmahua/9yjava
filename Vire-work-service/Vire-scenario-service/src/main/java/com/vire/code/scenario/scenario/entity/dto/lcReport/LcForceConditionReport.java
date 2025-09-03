package com.vire.code.scenario.scenario.entity.dto.lcReport;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

@Data
public class LcForceConditionReport {

    /**
     * 应用条件ID
     */
    @ExcelProperty(value = "应用条件ID", index = 0)
    @ColumnWidth(value = 20)
    private String id;

    /**
     * 载荷挂载ID
     */
    @ExcelProperty(value = "载荷挂载ID", index = 1)
    @ColumnWidth(value = 20)
    private String PayloadMountedId;

    /**
     * 载荷能力ID
     */
    @ExcelProperty(value = "载荷能力ID", index = 2)
    @ColumnWidth(value = 20)
    private String PayloadCapacityId;

    /**
     * 侦察目标高度
     */
    @ExcelProperty(value = "侦察目标高度", index = 3)
    @ColumnWidth(value = 20)
    private String targetAltitude;

    /**
     * 目标显隐状态
     */
    @ExcelProperty(value = "目标显隐状态", index = 4)
    @ColumnWidth(value = 20)
    private String targetVisibilityState;

    /**
     * 目标大小
     */
    @ExcelProperty(value = "目标大小", index = 5)
    @ColumnWidth(value = 20)
    private String targetSize;

    /**
     * 目标类型
     */
    @ExcelProperty(value = "目标类型", index = 6)
    @ColumnWidth(value = 20)
    private String targetType;
    /**
     * 目标描述
     */
    @ExcelProperty(value = "目标描述", index = 7)
    @ColumnWidth(value = 20)
    private String targetDesc;
    /**
     * 目标频段
     */
    @ExcelProperty(value = "目标频段", index = 8)
    @ColumnWidth(value = 20)
    private String targetPd;
}
