package com.vire.code.scenario.scenario.entity.dto.lcReport;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

@Data
public class LcForceLocationReport {

    /**
     * 驻地信息ID
     */
    @ExcelProperty(value = "驻地信息ID", index = 0)
    @ColumnWidth(value = 20)
    private String id;

    /**
     * 驻地名称
     */
    @ExcelProperty(value = "驻地名称", index = 1)
    @ColumnWidth(value = 20)
    private String locationName;

    /**
     * 经度
     */
    @ExcelProperty(value = "经度", index = 2)
    @ColumnWidth(value = 20)
    private String lon;

    /**
     * 纬度
     */
    @ExcelProperty(value = "纬度", index = 3)
    @ColumnWidth(value = 20)
    private String lat;

    /**
     * 驻地类型
     */
    @ExcelProperty(value = "驻地类型", index = 4)
    @ColumnWidth(value = 20)
    private String locationType;
    /**
     * 驻地地址
     */
    @ExcelProperty(value = "驻地地址", index = 5)
    @ColumnWidth(value = 20)
    private String locationAddress;


}
