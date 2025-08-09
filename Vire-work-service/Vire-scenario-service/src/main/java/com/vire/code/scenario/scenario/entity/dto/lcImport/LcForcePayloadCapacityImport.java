package com.vire.code.scenario.scenario.entity.dto.lcImport;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.vire.code.base.annotation.ExcelTitle;
import lombok.Data;

@Data
public class LcForcePayloadCapacityImport {

    /**
     * 载荷能力ID
     */
    @ExcelTitle(column = 0, name = "载荷能力ID")
    private Long id;

    /**
     * 侦察半径 发现距离
     */
    @ExcelTitle(column = 1, name = "发现距离")
    private Float scoutRadius;

    /**
     * 分辨率
     */
    @ExcelTitle(column = 2, name = "分辨率")
    private String resolution;

    /**
     * 识别距离
     */
    @ExcelTitle(column = 3, name = "识别距离")
    private Float recognitionDistance;

    /**
     * 视场角范围
     */
    @ExcelTitle(column = 4, name = "视场角范围")
    private String scjfw;

    /**
     * 镜头像元数量
     */
    @ExcelTitle(column = 5, name = "镜头像元数量")
    private String jtxysl;

    /**
     * 转动范围
     */
    @ExcelTitle(column = 6, name = "转动范围")
    private String zdfw;

    /**
     * 定位精度
     */
    @ExcelTitle(column = 7, name = "定位精度")
    private String dwjd;

    /**
     * 载荷模式
     */
    @ExcelTitle(column = 8, name = "载荷模式")
    private String zhms;

    /**
     * 成像幅宽
     */
    @ExcelTitle(column = 9, name = "成像幅宽")
    private String cxfk;

    /**
     * 成像侦率
     */
    @ExcelTitle(column = 10, name = "成像侦率")
    private String cxzl;

    /**
     * 收容范围
     */
    @ExcelTitle(column = 11, name = "收容范围")
    private String srfw;

    /**
     * 收容面积
     */
    @ExcelTitle(column = 12, name = "收容面积")
    private String srmj;

    /**
     * 载荷挂载类型
     */
    @ExcelTitle(column = 13, name = "载荷挂载类型")
    private String payloadMountingType;

    /**
     * 飞行高度
     */
    @ExcelTitle(column = 14, name = "飞行高度")
    private String fxgd;

    /**
     * 续航时间
     */
    @ExcelTitle(column = 15, name = "续航时间")
    private String xhsj;
}
