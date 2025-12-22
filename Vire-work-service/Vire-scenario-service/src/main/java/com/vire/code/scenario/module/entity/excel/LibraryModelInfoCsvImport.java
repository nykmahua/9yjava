package com.vire.code.scenario.module.entity.excel;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import lombok.Data;

@Data
public class LibraryModelInfoCsvImport {


    /**
     * 模型名称
     */
    @ExcelProperty(value = "模型名称")
    private String module;

    /**
     * 实例组件或模版组件
     */
    @ExcelProperty(value = "模型型号")
    private String moduleCustomName;

    /**
     * 实体模型.平台组件模型.其他组件.目标特性组件.光学特性组件
     */
    @ExcelProperty(value = "物理域分类")
    private String modelClassification;
    @ExcelProperty(value = "类型分类")
    private String modelTypeFir;
    @ExcelProperty(value = "具体分类")
    private String modelTypeSec;

    /**
     * 模型描述
     */
    @ExcelProperty(value = "模型描述")
    private String described;

    @ExcelProperty(value = "国别")
    private String state;

    @ExcelProperty(value = "军标")
    private String symbol;

    /**
     * 阵营，红蓝方
     */
    @ExcelIgnore
    private String side;

    /**
     * 组成相似性
     */
    @ExcelProperty(value = "组成相似性")
    private String similarityComp;

    /**
     * 性能相似性
     */
    @ExcelProperty(value = "性能相似性")
    private String similarityPerform;

    /**
     * 过程相似性
     */
    @ExcelProperty(value = "过程相似性")
    private String similarityProc;

    /**
     * 作战使用相似性
     */
    @ExcelProperty(value = "作战使用相似性")
    private String similarityWar;

    /**
     * 总可信度
     */
    @ExcelProperty(value = "总可信度")
    private String similarityTotal;

    @ExcelProperty(value = "图片")
    private String image;

    //    @ExcelTitle(name = "三维模型")
    @ExcelProperty(value = "三维模型\n(B端）")
    private String threeDimension;

    @ExcelIgnore
    private String classification;
}
