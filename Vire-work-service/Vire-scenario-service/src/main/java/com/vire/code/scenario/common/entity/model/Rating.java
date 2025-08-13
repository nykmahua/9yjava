package com.vire.code.scenario.common.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 
 * @TableName RATING
 */
@TableName(value ="RATING")
@Data
public class Rating {
    /**
     * 主键
     */
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    /**
     * 评分
     */
    @TableField(value = "RATING")
    private Integer rating;

    /**
     * 类型
     */
    @TableField(value = "TYPE")
    private Integer type;

    /**
     * 业务ID
     */
    @TableField(value = "BUSINESS_ID")
    private Long businessId;

    /**
     * 用户
     */
    @TableField(value = "USER_ID")
    private Long userId;

    /**
     * 维度
     */
    @TableField(value = "DIM")
    private Integer dim;
}