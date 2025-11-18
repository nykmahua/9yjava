package com.vire.code.scenario.scenario.entity.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.vire.code.base.annotation.ExcelTitle;
import lombok.Data;

@Data
public class LcForceScenarioListReportDTO {

    @ExcelProperty(value = "节点ID", index = 0)
    @ColumnWidth(value = 20)
    private String forceId;

    @ExcelProperty(value = "父级ID", index = 1)
    @ColumnWidth(value = 20)
    private String parentId;

    @ExcelProperty(value = "节点名称", index = 2)
    @ColumnWidth(value = 20)
    private String forceName;

    @ExcelProperty(value = "父级名称", index = 3)
    @ColumnWidth(value = 20)
    private String parentName;

    @ExcelProperty(value = "阵营", index = 4)
    @ColumnWidth(value = 20)
    private String formation;

    @ExcelIgnore
    //@ExcelProperty(value = "平台ID", index = 0)
    private String platformId;

    @ExcelProperty(value = "节点类型", index = 5)
    @ColumnWidth(value = 15)
    private String type;

    @ExcelIgnore
    //@ExcelProperty(value = "平台类型", index = 4)
    private String platformType;

    @ExcelProperty(value = "装备类型", index = 6)
    @ColumnWidth(value = 20)
    private String platformName;

    @ExcelIgnore
    //@ExcelProperty(value = "图片ID", index = 0)
    private Long pictureId;

    @ExcelProperty(value = "经度", index = 7)
    @ColumnWidth(value = 15)
    private String lon;

    @ExcelProperty(value = "纬度", index = 8)
    @ColumnWidth(value = 15)
    private String lat;

    @ExcelProperty(value = "高度", index = 9)
    @ColumnWidth(value = 15)
    private String alt;

    @ExcelProperty(value = "总数", index = 10)
    @ColumnWidth(value = 15)
    private Integer platformNum;

    @ExcelProperty(value = "3D模型名称", index = 11)
    @ColumnWidth(value = 20)
    private String resource3dName;

    @ExcelProperty(value = "2D模型资源名称", index = 12)
    @ColumnWidth(value = 20)
    private String imageName;

    @ExcelProperty(value = "是否为基础设施", index = 13)
    @ColumnWidth(value = 20)
    private String infrastructure;

    @ExcelProperty(value = "地址", index = 14)
    @ColumnWidth(value = 20)
    private String address;

    @ExcelIgnore
    //@ExcelProperty(value = "3D模型资源", index = 11)
    private String resource3d;

    @ExcelIgnore
    //@ExcelProperty(value = "3D模型资源ID", index = 10)
    private String resource3dId;

    @ExcelIgnore
    // @ExcelProperty(value = "2D模型资源ID", index = 13)
    private String imageId;

//    @ExcelProperty(value = "装备类型名称", index = 11)
//    @ColumnWidth(value = 20)
//    private String forceGenId;

    @ExcelTitle(column = 15, name = "区域")
    @ExcelIgnore
    private String shapeJson;
}
