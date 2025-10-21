package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * <p>
 * 平台模型参数表实体类
 * </p>
 *
 * @author hefs@vire.cn
 * @date 2025-10-21 09:25:44
 */
@TableName("MODEL_PLATFORM_PARAMETER")
@Data
public class ModelPlatformParameter implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 模型名称
     */
    @TableField("NAME")
    private String name;

    /**
     * 阵营
     */
    @TableField("SIDE")
    private String side;

    /**
     * 经度
     */
    @TableField("LONGITUDE")
    private BigDecimal longitude;

    /**
     * 纬度
     */
    @TableField("LATITUDE")
    private BigDecimal latitude;

    /**
     * 高度
     */
    @TableField("ALTITUDE")
    private BigDecimal altitude;

    /**
     * 高度单位
     */
    @TableField("ALTITUDE_UNIT")
    private String altitudeUnit;

    /**
     * 探测范围
     */
    @TableField("DETECT_RANGE")
    private BigDecimal detectRange;

    /**
     * 探测范围单位
     */
    @TableField("DETECT_RANGE_UNIT")
    private String detectRangeUnit;

    /**
     * 探测概率
     */
    @TableField("DETECT_PROBABILITY")
    private BigDecimal detectProbability;

    /**
     * 探测频率
     */
    @TableField("DETECT_FREQUENCY")
    private BigDecimal detectFrequency;

    /**
     * 识别概率
     */
    @TableField("RECOGNITION_PROBABILITY")
    private BigDecimal recognitionProbability;

    /**
     * 想定ID
     */
    @TableField("SCENARIO_ID")
    private Long scenarioId;
}
