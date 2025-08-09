package com.vire.code.scenario.scenario.entity.dto.lcImport;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.vire.code.base.annotation.ExcelTitle;
import lombok.Data;

@Data
public class LcForceConditionImport {

    /**
     * 应用条件ID
     */
    @ExcelTitle(column = 0, name = "应用条件ID")
    private Long id;

    /**
     * 载荷挂载ID
     */
    @ExcelTitle(column = 1, name = "载荷挂载ID")
    private Long PayloadMountedId;

    /**
     * 载荷能力ID
     */
    @ExcelTitle(column = 2, name = "载荷能力ID")
    private Long PayloadCapacityId;

    /**
     * 侦察目标高度
     */
    @ExcelTitle(column = 3, name = "侦察目标高度")
    private String targetAltitude;

    /**
     * 目标显隐状态
     */
    @ExcelTitle(column = 4, name = "目标显隐状态")
    private String targetVisibilityState;

    /**
     * 目标大小
     */
    @ExcelTitle(column = 5, name = "目标大小")
    private String targetSize;

    /**
     * 目标类型
     */
    @ExcelTitle(column = 6, name = "目标类型")
    private String targetType;
    /**
     * 目标描述
     */
    @ExcelTitle(column = 7, name = "目标描述")
    private String targetDesc;
    /**
     * 目标频段
     */
    @ExcelTitle(column = 8, name = "目标频段")
    private String targetPd;
}
