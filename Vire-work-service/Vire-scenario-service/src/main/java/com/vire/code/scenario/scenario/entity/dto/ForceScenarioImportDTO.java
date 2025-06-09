package com.vire.code.scenario.scenario.entity.dto;

import com.vire.code.base.annotation.ExcelTitle;
import lombok.Data;

@Data
public class ForceScenarioImportDTO {

    private Long forceId;

    private Long parentId;

    @ExcelTitle(column = 0, name = "节点名称")
    private String forceName;

    @ExcelTitle(column = 1, name = "父级名称")
    private String parentName;

    @ExcelTitle(column = 2, name = "阵营")
    private String formation;

    @ExcelTitle(column = 3, name = "节点类型")
    private String type;

    @ExcelTitle(column = 4, name = "装备类型")
    private String platformName;

    @ExcelTitle(column = 5, name = "图片ID")
    private Long pictureId;

    @ExcelTitle(column = 6, name = "经度")
    private String lon;

    @ExcelTitle(column = 7, name = "纬度")
    private String lat;

    @ExcelTitle(column = 8, name = "高度")
    private String alt;

    @ExcelTitle(column = 9, name = "总数")
    private Integer platformNum;

    @ExcelTitle(column = 10, name = "3D模型名称")
    private String resource3dName;

    @ExcelTitle(column = 11, name = "2D模型资源名称")
    private String imageName;

    @ExcelTitle(column = 12, name = "装备类型名称")
    private String forceGenId;

    private String tmpPath;

}
