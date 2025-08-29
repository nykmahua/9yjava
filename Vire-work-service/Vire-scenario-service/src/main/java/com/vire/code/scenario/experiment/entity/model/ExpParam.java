package com.vire.code.scenario.experiment.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;


@TableName(value ="EXP_PARAM")
@Data
public class ExpParam {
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
     * 数据类型
     */
    @TableField(value = "TYPE")
    private String type;

    /**
     * 单位
     */
    @TableField(value = "UNIT")
    private String unit;

    /**
     * 描述
     */
    @TableField(value = "DESCRIPTION")
    private String description;

    /**
     * 方案ID
     */
    @TableField(value = "SCHEME_ID")
    private Long schemeId;

}