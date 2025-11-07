package com.vire.code.evaluate.entity.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.vire.code.base.annotation.ExcelTitle;
import lombok.Data;

/**
 * 外部评估数据导入
 *
 * @author limeijin@vire.cn
 * @since 2024/8/5 16:56
 */
@Data
public class EvaluateDataImport {
    @ExcelTitle(column = 0, name = "数据项")
    @ExcelProperty(index = 0, value = "数据项")
    private String dataItemName;
    @ExcelTitle(column = 1, name = "时间")
    @ExcelProperty(index = 1, value = "时间")
    private double time;
    @ExcelTitle(column = 2, name = "值")
    @ExcelProperty(index = 2, value = "值")
    private double value;
}
