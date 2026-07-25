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
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@TableName("ee_indicator_system_classification")
public class IndicatorSystemClassification implements Serializable {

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

    @TableField("USER_ID")
    private Long userId;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getId() {
        return id;
    }

    public IndicatorSystemClassification setId(Integer id) {
        this.id = id;
        return this;
    }

    public Integer getParentId() {
        return parentId;
    }

    public IndicatorSystemClassification setParentId(Integer parentId) {
        this.parentId = parentId;
        return this;
    }

    public String getName() {
        return name;
    }

    public IndicatorSystemClassification setName(String name) {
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
