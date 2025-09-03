package com.vire.code.scenario.experiment.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


@TableName(value = "EXP_SCHEME")
@Data
public class ExpScheme {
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
     * 设计方法
     */
    @TableField(value = "DESIGN_METHOD")
    private String designMethod;

    /**
     * 描述
     */
    @TableField(value = "DESCRIPTION")
    private String description;

}