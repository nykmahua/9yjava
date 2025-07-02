package com.vire.code.evaluate.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.io.Serializable;

/**
 * <p>
 * 指标体系分类信息表实体类
 * </p>
 *
 */
@TableName("indicator_system_classification")
public class IndicatorSystemClassificationTarget implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 分类id
     */
    @TableId(value = "ID", type = IdType.AUTO)
    private Integer id;

    /**
     * 父分类id
     */
    @TableField("PARENT_ID")
    private Integer parentId;

    /**
     * 名称
     */
    @TableField("NAME")
    private String name;

    public Integer getId() {
        return id;
    }

    public IndicatorSystemClassificationTarget setId(Integer id) {
        this.id = id;
        return this;
    }

    public Integer getParentId() {
        return parentId;
    }

    public IndicatorSystemClassificationTarget setParentId(Integer parentId) {
        this.parentId = parentId;
        return this;
    }

    public String getName() {
        return name;
    }

    public IndicatorSystemClassificationTarget setName(String name) {
        this.name = name;
        return this;
    }

    @Override
    public String toString() {
        return "IndicatorSystemClassification{" +
            "id = " + id +
            ", parentId = " + parentId +
            ", name = " + name +
        "}";
    }
}
