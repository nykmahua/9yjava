package com.vire.code.evaluate.entity.vo;

import com.vire.code.base.annotation.ExcelTitle;
import lombok.Data;

@Data
public class EvaluateDataVo {

    @ExcelTitle(name = "数据项")
    private String name;

    @ExcelTitle(name = "时间")
    private String time;

    @ExcelTitle(name = "值")
    private String value;

}
