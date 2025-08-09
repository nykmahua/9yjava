package com.vire.code.scenario.scenario.entity.dto.lcImport;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.vire.code.base.annotation.ExcelTitle;
import lombok.Data;

@Data
public class LcForceOrganizationImport {

    /**
     * 部队编制ID
     */
    @ExcelTitle(column = 0, name = "部队编制ID")
    private Long forceId;

    /**
     * 部队编制名称
     */
    @ExcelTitle(column = 1, name = "部队编制名称")
    private String forceName;

    /**
     * 部队编制层级
     */
    @ExcelTitle(column = 2, name = "部队编制层级")
    private String forceLevel;

    /**
     * 隶属上级单位
     */
    @ExcelTitle(column = 3, name = "隶属上级单位")
    private Long parentId;

    /**
     * 军兵种
     */
    @ExcelTitle(column = 4, name = "军兵种")
    private String forceArms;

    /**
     * 战区方向
     */
    @ExcelTitle(column = 5, name = "战区方向")
    private String theater;

    /**
     * 层级类型
     */
    @ExcelTitle(column = 6, name = "层级类型")
    private String type;

    /**
     * 国别
     */
    @ExcelTitle(column = 7, name = "国别")
    private String country;
}
