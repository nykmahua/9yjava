package com.vire.code.scenario.scenario.entity.dto.lcReport;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

@Data
public class LcForcePayloadCapacityReport {

    /**
     * 载荷能力ID
     */
    @ExcelProperty(value = "载荷能力ID", index = 0)
    @ColumnWidth(value = 20)
    private String id;

    /**
     * 侦察半径 发现距离
     */
    @ExcelProperty(value = "发现距离", index = 1)
    @ColumnWidth(value = 20)
    private Float scoutRadius;

    /**
     * 分辨率
     */
    @ExcelProperty(value = "分辨率", index = 2)
    @ColumnWidth(value = 20)
    private String resolution;

    /**
     * 识别距离
     */
    @ExcelProperty(value = "识别距离", index = 3)
    @ColumnWidth(value = 20)
    private Float recognitionDistance;

    /**
     * 视场角范围
     */
    @ExcelProperty(value = "视场角范围", index = 4)
    @ColumnWidth(value = 20)
    private String scjfw;

    /**
     * 镜头像元数量
     */
    @ExcelProperty(value = "镜头像元数量", index = 5)
    @ColumnWidth(value = 20)
    private String jtxysl;

    /**
     * 转动范围
     */
    @ExcelProperty(value = "转动范围", index = 6)
    @ColumnWidth(value = 20)
    private String zdfw;

    /**
     * 定位精度
     */
    @ExcelProperty(value = "定位精度", index = 7)
    @ColumnWidth(value = 20)
    private String dwjd;

    /**
     * 载荷模式
     */
    @ExcelProperty(value = "载荷模式", index = 8)
    @ColumnWidth(value = 20)
    private String zhms;

    /**
     * 成像幅宽
     */
    @ExcelProperty(value = "成像幅宽", index = 9)
    @ColumnWidth(value = 20)
    private String cxfk;

    /**
     * 成像侦率
     */
    @ExcelProperty(value = "成像侦率", index = 10)
    @ColumnWidth(value = 20)
    private String cxzl;

    /**
     * 收容范围
     */
    @ExcelProperty(value = "收容范围", index = 11)
    @ColumnWidth(value = 20)
    private String srfw;

    /**
     * 收容面积
     */
    @ExcelProperty(value = "收容面积", index = 12)
    @ColumnWidth(value = 20)
    private String srmj;

    /**
     * 载荷挂载类型
     */
    @ExcelProperty(value = "载荷挂载类型", index = 13)
    @ColumnWidth(value = 20)
    private String payloadMountingType;

    /**
     * 飞行高度
     */
    @ExcelProperty(value = "飞行高度", index = 14)
    @ColumnWidth(value = 20)
    private String fxgd;

    /**
     * 续航时间
     */
    @ExcelProperty(value = "续航时间", index = 15)
    @ColumnWidth(value = 20)
    private String xhsj;
}
