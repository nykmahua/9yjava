package com.vire.code.evaluate.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 算子信息实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:47
 */
@Data
@TableName("ee_operator_info")
public class OperatorInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "ID", type = IdType.AUTO)
    private Integer id;

    /**
     * 名称
     */
    @TableField("NAME")
    private String name;

    /**
     * 0基础类型、1自定义类型
     */
    @TableField("TYPE")
    private Integer type;

    /**
     * 算子数据，暂定json string
     */
    @TableField("DATA")
    private String data;

    /**
     * 描述
     */
    @TableField("DESCRIPTION")
    private String description;

}
