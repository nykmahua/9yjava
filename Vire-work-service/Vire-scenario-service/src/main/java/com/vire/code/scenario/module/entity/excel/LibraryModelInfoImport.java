package com.vire.code.scenario.module.entity.excel;

import com.vire.code.base.annotation.ExcelTitle;
import lombok.Data;

/**
 * @author limeijin@vire.cn
 * @since 2024/9/4 14:21
 */
@Data
public class LibraryModelInfoImport {

    /**
     * 模型名称
     */
    @ExcelTitle(name = "模型名称")
    private String module;

    /**
     * 实例组件或模版组件
     */
    @ExcelTitle(name = "模型型号")
    private String moduleCustomName;

    /**
     * 实体模型.平台组件模型.其他组件.目标特性组件.光学特性组件
     */
    @ExcelTitle(name = "物理域分类")
    private String modelClassification;
    @ExcelTitle(name = "类型分类")
    private String modelTypeFir;
    @ExcelTitle(name = "具体分类")
    private String modelTypeSec;

    /**
     * 模型描述
     */
    @ExcelTitle(name = "模型描述")
    private String described;

    @ExcelTitle(name = "国别")
    private String state;

    @ExcelTitle(name = "军标")
    private String symbol;

    /**
     * 阵营，红蓝方
     */
    private String side;

    /**
     * 组成相似性
     */
    @ExcelTitle(name = "组成相似性")
    private String similarityComp;

    /**
     * 性能相似性
     */
    @ExcelTitle(name = "性能相似性")
    private String similarityPerform;

    /**
     * 过程相似性
     */
    @ExcelTitle(name = "过程相似性")
    private String similarityProc;

    /**
     * 作战使用相似性
     */
    @ExcelTitle(name = "作战使用相似性")
    private String similarityWar;

    /**
     * 总可信度
     */
    @ExcelTitle(name = "总可信度")
    private String similarityTotal;

    @ExcelTitle(name = "图片")
    private String image;

//    @ExcelTitle(name = "三维模型")
    @ExcelTitle(name = "三维模型\n(B端）")
    private String threeDimension;

    private String classification;
}
