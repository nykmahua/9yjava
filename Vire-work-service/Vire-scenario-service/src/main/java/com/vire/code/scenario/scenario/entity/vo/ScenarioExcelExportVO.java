package com.vire.code.scenario.scenario.entity.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ScenarioExcelExportVO {

    @ApiModelProperty(value = "序号")
    @ExcelProperty(value = "序号",order = 1)
    private Long serialNumber;

    @ApiModelProperty(value = "想定名称")
    @ExcelProperty(value = "想定名称",order = 2)
    @ColumnWidth(20)
    private String scenarioName;

    @ApiModelProperty(value = "当前使用启动文件")
    @ExcelProperty(value = "当前使用启动文件",order = 3)
    @ColumnWidth(30)
    private String currentUseStartUpTxt;

    @ApiModelProperty(value = "启动文件")
    @ExcelProperty(value = "启动文件",order = 4)
    @ColumnWidth(20)
    private String startUpTxt;

    @ApiModelProperty(value = "标签")
    @ExcelProperty(value = "标签",order = 5)
    @ColumnWidth(30)
    private String tags;

    @ApiModelProperty(value = "封面")
    @ExcelProperty(value = "封面",order = 6)
    @ColumnWidth(30)
    private String coverUrl;

    @ApiModelProperty(value = "创建时间")
    @ExcelProperty(value = "创建时间",order = 7)
    @ColumnWidth(20)
    private String createdTime;

    @ApiModelProperty(value = "描述")
    @ExcelProperty(value = "描述",order = 8)
    @ColumnWidth(50)
    private String described;
}
