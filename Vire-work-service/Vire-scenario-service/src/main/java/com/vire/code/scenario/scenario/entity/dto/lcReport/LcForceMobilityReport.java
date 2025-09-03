package com.vire.code.scenario.scenario.entity.dto.lcReport;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import lombok.Data;

@Data
public class LcForceMobilityReport {

    /**
     * 机动能力ID
     */
    @ExcelProperty(value = "机动能力ID", index = 0)
    @ColumnWidth(value = 20)
    private String id;

    /**
     * 装备ID
     */
    @ExcelProperty(value = "装备ID", index = 1)
    @ColumnWidth(value = 20)
    private String moduleId;

    /**
     * 作战半径
     */
    @ExcelProperty(value = "作战半径", index = 2)
    @ColumnWidth(value = 20)
    private Float combatRadius;

    /**
     * 巡航速度
     */
    @ExcelProperty(value = "巡航速度", index = 3)
    @ColumnWidth(value = 20)
    private String cruisingSpeed;

    /**
     * 最大速度
     */
    @ExcelProperty(value = "最大速度", index = 4)
    @ColumnWidth(value = 20)
    private String maxSpeed;

    /**
     * 最大载油
     */
    @ExcelProperty(value = "最大载油", index = 5)
    @ColumnWidth(value = 20)
    private String maxFuel;

    /**
     * 平均油耗
     */
    @ExcelProperty(value = "平均油耗", index = 6)
    @ColumnWidth(value = 20)
    private String avgUseFuel;

    /**
     * 最大航程
     */
    @ExcelProperty(value = "最大航程", index = 7)
    @ColumnWidth(value = 20)
    private String maxRange;

    /**
     * 续航时间
     */
    @ExcelProperty(value = "续航时间", index = 8)
    @ColumnWidth(value = 20)
    private String enduranceTime;

    /**
     * 实用升限
     */
    @ExcelProperty(value = "实用升限", index = 9)
    @ColumnWidth(value = 20)
    private String ceiling;

    /**
     * 最小转弯半径
     */
    @ExcelProperty(value = "最小转弯半径", index = 10)
    @ColumnWidth(value = 20)
    private String mtr;

    /**
     * 起降条件
     */
    @ExcelProperty(value = "起降条件", index = 11)
    @ColumnWidth(value = 20)
    private String tolc;

    /**
     * 起飞滑跑距离
     */
    @ExcelProperty(value = "起飞滑跑距离", index = 12)
    @ColumnWidth(value = 20)
    private String tora;

    /**
     * 降落滑跑距离
     */
    @ExcelProperty(value = "降落滑跑距离", index = 13)
    @ColumnWidth(value = 20)
    private String lgd;

    /**
     * 续航力
     */
    @ExcelProperty(value = "续航力", index = 14)
    @ColumnWidth(value = 20)
    private String endurance;

    /**
     * 航速
     */
    @ExcelProperty(value = "航速", index = 15)
    @ColumnWidth(value = 20)
    private String speed;

    /**
     * 最大升限
     */
    @ExcelProperty(value = "最大升限", index = 16)
    @ColumnWidth(value = 20)
    private String maxCeiling;

//----------------------轨道六根树------------------------

    /**
     * 半长轴
     */
    @ExcelProperty(value = "半长轴", index = 17)
    @ColumnWidth(value = 20)
    private String semiMajorAxis;

    /**
     * 离心率
     */
    @ExcelProperty(value = "离心率", index = 18)
    @ColumnWidth(value = 20)
    private String eccentricity;

    /**
     * 轨道倾角
     */
    @ExcelProperty(value = "轨道倾角", index = 19)
    @ColumnWidth(value = 20)
    private String inclination;

    /**
     * 右旋升交点赤经
     */
    @ExcelProperty(value = "右旋升交点赤经", index = 20)
    @ColumnWidth(value = 20)
    private String raan;

    /**
     * 近地点幅角
     */
    @ExcelProperty(value = "近地点幅角", index = 21)
    @ColumnWidth(value = 20)
    private String argumentOfPeriapsis;

    /**
     * 平近地点角
     */
    @ExcelProperty(value = "平近地点角", index = 22)
    @ColumnWidth(value = 20)
    private String meanAnomaly;
}
