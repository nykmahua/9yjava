package com.vire.code.scenario.scenario.entity.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.vire.code.base.annotation.ExcelTitle;
import lombok.Data;

@Data
public class LcForceProgrammingImportDTO {

//    @ExcelTitle(column = 0, name = "兵力编成ID")
    private Long forceId;

    @ExcelTitle(column = 0, name = "节点名称")
    private String forceName;

    @ExcelIgnore
//    @ExcelTitle(column = 2, name = "兵力编成父ID")
    private Long parentId;

    @ExcelTitle(column = 1, name = "父级名称")
    private String parentName;

    @ExcelTitle(column = 2, name = "阵营")
    private String formation;

//    @ExcelTitle(column = 3, name = "平台ID")
    private String platformId;

    @ExcelTitle(column = 3, name = "节点类型")
    private String type;

//    @ExcelTitle(column = 4, name = "平台类型")
    private String platformType;

    @ExcelTitle(column = 4, name = "装备类型")
    private String platformName;

//    @ExcelTitle(column = 8, name = "图片ID")
    private Long pictureId;

    @ExcelTitle(column = 5, name = "经度")
    private String lon;

    @ExcelTitle(column = 6, name = "纬度")
    private String lat;

    @ExcelTitle(column = 7, name = "高度")
    private String alt;

    @ExcelTitle(column = 8, name = "总数")
    private Integer platformNum;

    @ExcelTitle(column = 9, name = "3D模型名称")
    private String resource3dName;

    //@ExcelTitle(column = 11, name = "3D模型资源")
    private String resource3d;

//    @ExcelTitle(column = 15, name = "3D模型资源ID")
    private String resource3dId;

//    @ExcelTitle(column = 16, name = "2D模型资源ID")
    private String imageId;

    @ExcelTitle(column = 10, name = "2D模型资源名称")
    private String imageName;

    @ExcelTitle(column = 11, name = "是否为基础设施")
    private String infrastructure;

    @ExcelTitle(column = 12, name = "地址")
    private String address;

    private String tmpPath;
}
