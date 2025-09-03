package com.vire.code.scenario.scenario.entity.dto.lcReport;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

@Data
public class LcForceOrganizationReport {

    /**
     * 部队编制ID
     */
    @ExcelProperty(value = "部队编制ID", index = 0)
    @ColumnWidth(value = 20)
    private String forceId;

    /**
     * 部队编制名称
     */
    @ExcelProperty(value = "部队编制名称", index = 1)
    @ColumnWidth(value = 20)
    private String forceName;

    /**
     * 部队编制层级
     */
    @ExcelProperty(value = "部队编制层级", index = 2)
    @ColumnWidth(value = 20)
    private String forceLevel;

    /**
     * 隶属上级单位
     */
    @ExcelProperty(value = "隶属上级单位", index = 3)
    @ColumnWidth(value = 20)
    private String parentId;

    /**
     * 军兵种
     */
    @ExcelProperty(value = "军兵种", index = 4)
    @ColumnWidth(value = 20)
    private String forceArms;

    /**
     * 战区方向
     */
    @ExcelProperty(value = "战区方向", index = 5)
    @ColumnWidth(value = 20)
    private String theater;

    /**
     * 层级类型
     */
    @ExcelProperty(value = "层级类型", index = 6)
    @ColumnWidth(value = 20)
    private String type;

    /**
     * 国别
     */
    @ExcelProperty(value = "国别", index = 7)
    @ColumnWidth(value = 20)
    private String country;
}
