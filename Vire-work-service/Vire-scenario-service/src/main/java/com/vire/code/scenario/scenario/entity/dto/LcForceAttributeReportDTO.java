package com.vire.code.scenario.scenario.entity.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

@Data
public class LcForceAttributeReportDTO {


    @ExcelIgnore
    @ExcelProperty(value = "兵力编成id", index = 0)
    private Long forceId;

    @ExcelProperty(value = "节点名称", index = 0)
    @ColumnWidth(value = 20)
    private String forceName;

    @ExcelProperty(value = "属性名", index = 1)
    @ColumnWidth(value = 20)
    private String attributeKey;

    @ExcelProperty(value = "属性值", index = 2)
    @ColumnWidth(value = 20)
    private String attributeValue;

    @ExcelIgnore
    @ExcelProperty(value = "属性名类型", index = 3)
    @ColumnWidth(value = 20)
    private String keyType;

    @ExcelIgnore
    @ExcelProperty(value = "属性值类型", index = 4)
    private String typeValue;

}
