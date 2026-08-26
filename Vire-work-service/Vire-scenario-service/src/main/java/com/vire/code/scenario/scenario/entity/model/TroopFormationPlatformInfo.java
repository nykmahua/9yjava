package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@TableName("SXD_TROOP_FORMATION_PLATFORM_INFO")
public class TroopFormationPlatformInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 兵力编程id
     */
    @TableField("RELATION_ID")
    private Long relationId;

    /**
     * 经度
     */
    @TableField("LON")
    private BigDecimal lon;

    /**
     * 维度
     */
    @TableField("LAT")
    private BigDecimal lat;

    /**
     * 高度
     */
    @TableField("ALTITUDE")
    private BigDecimal altitude;

    /**
     * 朝向
     */
    @TableField("HEADING")
    private BigDecimal heading;

    /**
     * 阵营
     */
    @TableField("SIDE")
    private String side;

    /**
     * 平台名称前缀
     */
    @TableField("NAME_PREFIX")
    private String namePrefix;

    /**
     * 编程编组类型信息
     */
    @TableField("LAYOUT_NAME")
    private String layoutName;

    /**
     * 平台名称信息
     */
    @TableField("PLAT_NAME")
    private String platName;

    /**
     * 平台下标
     */
    @TableField("PLAT_INDEX")
    private Integer platIndex;

    /**
     * 想定id
     */
    @TableField("SCENARIO_ID")
    private Long scenarioId;

    @TableField("CHAIN_NAME")
    private String chainName;

}
