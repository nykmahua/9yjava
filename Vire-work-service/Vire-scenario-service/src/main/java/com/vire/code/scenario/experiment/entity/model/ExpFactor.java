package com.vire.code.scenario.experiment.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


@TableName(value = "EXP_FACTOR")
@Data
public class ExpFactor {
    /**
     * 主键
     */
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 名称
     */
    @TableField(value = "NAME")
    private String name;

    /**
     * 宏
     */
    @TableField(value = "MACRO")
    private String macro;

    /**
     * 设计方法
     */
    @TableField(value = "DESIGN_METHOD")
    private String designMethod;

    /**
     * 最小值
     */
    @TableField(value = "MIN_VALUE")
    private double minValue;

    /**
     * 最大值
     */
    @TableField(value = "MAX_VALUE")
    private double maxValue;

    /**
     * 均值
     */
    @TableField(value = "AVG_VALUE")
    private double avgValue;

    /**
     * 方差
     */
    @TableField(value = "VARIANCE")
    private double variance;

    /**
     * 水平数
     */
    @TableField(value = "NUMBER_OF_LEVEL")
    private int numberOfLevel;

    /**
     * 参数ID
     */
    @TableField(value = "PARAM_ID")
    private Long paramId;

    /**
     * 方案ID
     */
    @TableField(value = "SCHEME_ID")
    private Long schemeId;

}