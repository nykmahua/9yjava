package com.vire.code.scenario.scenario.entity.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.vire.code.base.annotation.ExcelTitle;
import lombok.Data;

@Data
public class LcForceAttributeImportDTO {

    @ExcelIgnore
    private Long forceId;

    @ExcelTitle(column = 0, name = "节点名称")
    private String forceName;

    @ExcelTitle(column = 1, name = "属性名")
    private String attributeKey;

    @ExcelTitle(column = 2, name = "属性值")
    private String attributeValue;

    @ExcelTitle(column = 3, name = "属性名称类型")
    private String keyType;

    @ExcelTitle(column = 4, name = "属性值类型")
    private String typeValue;

}
