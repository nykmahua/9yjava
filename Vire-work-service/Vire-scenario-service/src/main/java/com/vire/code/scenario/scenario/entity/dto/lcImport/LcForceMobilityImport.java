package com.vire.code.scenario.scenario.entity.dto.lcImport;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.vire.code.base.annotation.ExcelTitle;
import lombok.Data;

@Data
public class LcForceMobilityImport {

    /**
     * 机动能力ID
     */
    @ExcelTitle(column = 0, name = "机动能力ID")
    private Long id;

    /**
     * 装备ID
     */
    @ExcelTitle(column = 1, name = "装备ID")
    private Long moduleId;

    /**
     * 作战半径
     */
    @ExcelTitle(column = 2, name = "作战半径")
    private Float combatRadius;

    /**
     * 巡航速度
     */
    @ExcelTitle(column = 3, name = "巡航速度")
    private String cruisingSpeed;

    /**
     * 最大速度
     */
    @ExcelTitle(column = 4, name = "最大速度")
    private String maxSpeed;

    /**
     * 最大载油
     */
    @ExcelTitle(column = 5, name = "最大载油")
    private String maxFuel;

    /**
     * 平均油耗
     */
    @ExcelTitle(column = 6, name = "平均油耗")
    private String avgUseFuel;

    /**
     * 最大航程
     */
    @ExcelTitle(column = 7, name = "最大航程")
    private String maxRange;

    /**
     * 续航时间
     */
    @ExcelTitle(column = 8, name = "续航时间")
    private String enduranceTime;

    /**
     * 实用升限
     */
    @ExcelTitle(column = 9, name = "实用升限")
    private String ceiling;

    /**
     * 最小转弯半径
     */
    @ExcelTitle(column = 10, name = "最小转弯半径")
    private String mtr;

    /**
     * 起降条件
     */
    @ExcelTitle(column = 11, name = "起降条件")
    private String tolc;

    /**
     * 起飞滑跑距离
     */
    @ExcelTitle(column = 12, name = "起飞滑跑距离")
    private String tora;

    /**
     * 降落滑跑距离
     */
    @ExcelTitle(column = 13, name = "降落滑跑距离")
    private String lgd;

    /**
     * 续航力
     */
    @ExcelTitle(column = 14, name = "续航力")
    private String endurance;

    /**
     * 航速
     */
    @ExcelTitle(column = 15, name = "航速")
    private String speed;

    /**
     * 最大升限
     */
    @ExcelTitle(column = 16, name = "最大升限")
    private String maxCeiling;

//----------------------轨道六根树------------------------

    /**
     * 半长轴
     */
    @ExcelTitle(column = 17, name = "半长轴")
    private String semiMajorAxis;

    /**
     * 离心率
     */
    @ExcelTitle(column = 18, name = "离心率")
    private String eccentricity;

    /**
     * 轨道倾角
     */
    @ExcelTitle(column = 19, name = "轨道倾角")
    private String inclination;

    /**
     * 右旋升交点赤经
     */
    @ExcelTitle(column = 20, name = "右旋升交点赤经")
    private String raan;

    /**
     * 近地点幅角
     */
    @ExcelTitle(column = 21, name = "近地点幅角")
    private String argumentOfPeriapsis;

    /**
     * 平近地点角
     */
    @ExcelTitle(column = 22, name = "平近地点角")
    private String meanAnomaly;
}
