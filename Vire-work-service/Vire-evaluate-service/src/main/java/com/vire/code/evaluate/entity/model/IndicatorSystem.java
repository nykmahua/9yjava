package com.vire.code.evaluate.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;

/**
 * <p>
 * 指标体系表实体类
 * </p>
 *
 * @author wuql@vire.cn
 * @date 2024-07-12 13:56:46
 */
@TableName("ee_indicator_system")
public class IndicatorSystem implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "ID", type = IdType.AUTO)
    private Integer id;

    /**
     * 名称
     */
    @TableField("NAME")
    private String name;

    /**
     * 指标体系分类ID
     */
    @TableField("CLASSIFICATION_ID")
    private Integer classificationId;

    /**
     * 描述信息
     */
    @TableField("DESCRIPTION")
    private String description;

    /**
     * 是否是复制 0-否，1-是
     */
    @TableField("IS_COPY")
    private Integer isCopy;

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

    public IndicatorSystem setId(Integer id) {
        this.id = id;
        return this;
    }

    public String getName() {
        return name;
    }

    public IndicatorSystem setName(String name) {
        this.name = name;
        return this;
    }

    public Integer getClassificationId() {
        return classificationId;
    }

    public IndicatorSystem setClassificationId(Integer classificationId) {
        this.classificationId = classificationId;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public IndicatorSystem setDescription(String description) {
        this.description = description;
        return this;
    }

    public Integer getIsCopy() {
        return isCopy;
    }

    public IndicatorSystem setIsCopy(Integer isCopy) {
        this.isCopy = isCopy;
        return this;
    }

    @Override
    public String toString() {
        return "IndicatorSystem{" +
            "id = " + id +
            ", name = " + name +
            ", classificationId = " + classificationId +
            ", description = " + description +
        "}";
    }
}
