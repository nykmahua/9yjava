package com.vire.code.scenario.scenario.entity.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
public class TroopFormationPlatformInfoVo implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 兵力编程id
     */
    private Long relationId;

    /**
     * 经度
     */
    private BigDecimal lon;

    /**
     * 维度
     */
    private BigDecimal lat;

    /**
     * 高度
     */
    private BigDecimal altitude;

    /**
     * 朝向
     */
    private BigDecimal heading;

    /**
     * 阵营
     */
    private String side;

    /**
     * 平台名称前缀
     */
    private String namePrefix;

    /**
     * 编程编组类型信息
     */
    private String layoutName;

    /**
     * 平台名称信息
     */
    private String platName;

    /**
     * 平台下标
     */
    private Integer platIndex;

    /**
     * 想定id
     */
    private Long scenarioId;

    private String chainName;

}
