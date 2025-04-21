package com.vire.code.scenario.module.entity.form;

import io.swagger.annotations.ApiModel;

import java.io.Serializable;

/**
 * <p>
 * 插入表单对象
 * </p>
 *
 * @author vire
 * @since 2024-04-09 17:12:41
 */
@ApiModel(value = "EpModelShortcutAddForm", description = "插入表单")
public class EpModelShortcutAddForm implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private Long categoryId;

    private Long userId;

    public Long getId() {
        return id;
    }

    public EpModelShortcutAddForm setId(Long id) {
        this.id = id;
        return this;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public EpModelShortcutAddForm setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
        return this;
    }

    public Long getUserId() {
        return userId;
    }

    public EpModelShortcutAddForm setUserId(Long userId) {
        this.userId = userId;
        return this;
    }

    @Override
    public String toString() {
        return "EpModelShortcut{" +
                "id = " + id +
                ", categoryId = " + categoryId +
                ", userId = " + userId +
                "}";
    }
}
