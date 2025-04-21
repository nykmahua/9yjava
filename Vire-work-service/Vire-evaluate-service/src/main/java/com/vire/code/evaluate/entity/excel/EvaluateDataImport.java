package com.vire.code.evaluate.entity.excel;

import com.vire.code.base.annotation.ExcelTitle;

/**
 * 外部评估数据导入
 * @author limeijin@vire.cn
 * @since 2024/8/5 16:56
 */
public class EvaluateDataImport {
    @ExcelTitle(column = 0,name = "数据项")
    private String dataItemName;
    @ExcelTitle(column = 1,name = "时间")
    private double time;
    @ExcelTitle(column = 2,name = "值")
    private double value;

    public String getDataItemName() {
        return dataItemName;
    }

    public EvaluateDataImport setDataItemName(String dataItemName) {
        this.dataItemName = dataItemName;
        return this;
    }

    public double getTime() {
        return time;
    }

    public EvaluateDataImport setTime(double time) {
        this.time = time;
        return this;
    }

    public double getValue() {
        return value;
    }

    public EvaluateDataImport setValue(double value) {
        this.value = value;
        return this;
    }
}
