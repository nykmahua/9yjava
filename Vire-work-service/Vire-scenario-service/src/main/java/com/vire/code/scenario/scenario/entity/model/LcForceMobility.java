package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("LC_FORCE_MOBILITY")
public class LcForceMobility {

    /**
     * 机动能力ID
     */
    @TableField(value = "ID")
    private Long id;

    /**
     * 装备ID
     */
    @TableField(value = "MODULE_ID")
    private Long moduleId;

    /**
     * 作战半径
     */
    @TableField(value = "COMBAT_RADIUS")
    private Float combatRadius;

    /**
     * 巡航速度
     */
    @TableField(value = "CRUISING_SPEED")
    private String cruisingSpeed;

    /**
     * 最大速度
     */
    @TableField(value = "MAX_SPEED")
    private String maxSpeed;

    /**
     * 最大载油
     */
    @TableField(value = "MAX_FUEL")
    private String maxFuel;

    /**
     * 平均油耗
     */
    @TableField(value = "AVG_USE_FUEL")
    private String avgUseFuel;

    /**
     * 最大航程
     */
    @TableField(value = "MAX_RANGE")
    private String maxRange;

    /**
     * 续航时间
     */
    @TableField(value = "ENDURANCE_TIME")
    private String enduranceTime;

    /**
     * 实用升限/最大升限
     */
    @TableField(value = "CEILING")
    private String ceiling;

    /**
     * 最小转弯半径
     */
    @TableField(value = "MTR")
    private String mtr;

    /**
     * 起降条件
     */
    @TableField(value = "TOLC")
    private String tolc;

    /**
     * 起飞滑跑距离
     */
    @TableField(value = "TORA")
    private String tora;

    /**
     * 降落滑跑距离
     */
    @TableField(value = "LGD")
    private String lgd;

    /**
     * 续航力
     */
    @TableField(value = "ENDURANCE")
    private String endurance;

    /**
     * 航速
     */
    @TableField(value = "SPEED")
    private String speed;

    /**
     * 最大升限
     */
    @TableField(value = "MAX_CEILING")
    private String maxCeiling;

//----------------------轨道六根树------------------------

    /**
     * 半长轴
     */
    @TableField(value = "SEMI_MAJOR_AXIS")
    private String semiMajorAxis;

    /**
     * 离心率
     */
    @TableField(value = "ECCENTRICITY")
    private String eccentricity;

    /**
     * 轨道倾角
     */
    @TableField(value = "INCLINATION")
    private String inclination;

    /**
     * 右旋升交点赤经
     */
    @TableField(value = "RAAN")
    private String raan;

    /**
     * 近地点幅角
     */
    @TableField(value = "ARGUMENT_OF_PERIAPSIS")
    private String argumentOfPeriapsis;

    /**
     * 平近地点角
     */
    @TableField(value = "MEAN_ANOMALY")
    private String meanAnomaly;
}
