package com.vire.code.evaluate.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.vire.code.evaluate.consts.enums.DataItemTypeEnum;
import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 评估数据项信息实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@Data
@TableName("ee_data_item_info")
public class DataItemInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "ID", type = IdType.AUTO)
    private Integer id;

    /**
     * 名称
     */
    @TableField("NAME")
    private String name;

    /**
     * 数据类型，如double、int、string等
     */
    @TableField("TYPE")
    private String type;

    /**
     * 单位
     */
    @TableField("UNIT")
    private String unit;

    /**
     * 名称
     */
    @TableField("ENGLISH_NAME")
    private String englishName;

    /**
     * 数据项类型
     */
    @TableField("ITEM_TYPE")
    private DataItemTypeEnum itemType;

    /**
     * 描述
     */
    @TableField("DESCRIPTION")
    private String description;

}
