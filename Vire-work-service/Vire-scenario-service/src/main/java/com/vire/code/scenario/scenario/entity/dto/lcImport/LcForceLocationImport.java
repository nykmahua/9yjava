package com.vire.code.scenario.scenario.entity.dto.lcImport;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.vire.code.base.annotation.ExcelTitle;
import lombok.Data;

@Data
public class LcForceLocationImport {

    /**
     * 驻地信息ID
     */
    @ExcelTitle(column = 0, name = "驻地信息ID")
    private Long id;

    /**
     * 驻地名称
     */
    @ExcelTitle(column = 1, name = "驻地名称")
    private String locationName;

    /**
     * 经度
     */
    @ExcelTitle(column = 2, name = "经度")
    private String lon;

    /**
     * 纬度
     */
    @ExcelTitle(column = 3, name = "纬度")
    private String lat;

    /**
     * 驻地类型
     */
    @ExcelTitle(column = 4, name = "驻地类型")
    private String locationType;
    /**
     * 驻地地址
     */
    @ExcelTitle(column = 5, name = "驻地地址")
    private String locationAddress;


}
