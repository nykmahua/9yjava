package com.vire.code.scenario.core.entity.vo.scenario.force;

import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class ScenarioForceCompositionExportVO {

    @ExcelProperty(value = "节点名称",order = 1)
    private String nodeName;

    @ExcelProperty(value = "父级名称")
    private String parentName;

    @ExcelProperty(value = "阵营")
    private String side;

    @ExcelProperty(value = "节点类型")
    private String nodeType;

    @ExcelProperty(value = "装备类型")
    private String platformTypeName;

    @ExcelProperty(value = "经度")
    private String longitude;

    @ExcelProperty(value = "纬度")
    private String latitude;

    @ExcelProperty(value = "高度")
    private String altitude;

    @ExcelProperty(value = "总数")
    private String total;

    @ExcelProperty(value = "3D模型名称")
    private String modelName3D;

    @ExcelProperty(value = "2D模型资源名称")
    private String modelResourceName2D;

    @ExcelProperty(value = "装备类型名称")
    private String name;
}
