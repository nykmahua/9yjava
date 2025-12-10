package com.vire.code.scenario.scenario.entity.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class LcForceProgrammingImportDTO {

    @ExcelProperty(index = 0, value = "节点ID")
    private String forceId;

    @ExcelProperty(index = 1, value = "父级ID")
    private String parentId;

    @ExcelProperty(index = 2, value = "节点名称")
    private String forceName;

    @ExcelProperty(index = 3, value = "父级名称")
    private String parentName;

    @ExcelProperty(index = 4, value = "阵营")
    private String formation;

    @ExcelIgnore
    private String platformId;

    @ExcelProperty(index = 5, value = "节点类型")
    private String type;

    @ExcelIgnore
    private String platformType;

    @ExcelProperty(index = 6, value = "装备类型")
    private String platformName;

    @ExcelIgnore
    private Long pictureId;

    @ExcelProperty(index = 7, value = "经度")
    private String lon;

    @ExcelProperty(index = 8, value = "纬度")
    private String lat;

    @ExcelProperty(index = 9, value = "高度")
    private String alt;

    @ExcelProperty(index = 10, value = "总数")
    private Integer platformNum;

    @ExcelProperty(index = 11, value = "3D模型名称")
    private String resource3dName;

    @ExcelProperty(index = 12, value = "2D模型资源名称")
    private String imageName;

    @ExcelProperty(index = 13, value = "是否为基础设施")
    private String infrastructure;

    @ExcelProperty(index = 14, value = "地址")
    private String address;

    @ExcelIgnore
    private String resource3d;

    @ExcelIgnore
    private String resource3dId;

    @ExcelIgnore
    private String imageId;

    @ExcelIgnore
    private String tmpPath;

    @ExcelIgnore
    private String shapeJson;

    @ExcelIgnore
    private String cameraInfo;

}
