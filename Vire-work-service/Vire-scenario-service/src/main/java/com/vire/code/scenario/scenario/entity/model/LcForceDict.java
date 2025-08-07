package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("LC_FORCE_DICT")
public class LcForceDict {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField(value = "DICT_CODE")
    private String dictCode;

    @TableField(value = "DICT_DESC")
    private String dictDesc;

    @TableField(value = "DICT_TYPE")
    private String dictType;

    @TableField(value = "DICT_TYPE_DESC")
    private String dictTypeDesc;

    @TableField(value = "PARENT_ID")
    private Long parentId;
}
