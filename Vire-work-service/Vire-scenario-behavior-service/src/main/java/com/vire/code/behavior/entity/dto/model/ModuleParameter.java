package com.vire.code.behavior.entity.dto.model;


import lombok.Data;

import java.io.Serializable;

@Data
public class ModuleParameter implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 名称
     */
    private String name;
    /**
     * 中文标签
     */
    private String label;
    /**
     * 描述
     */
    private String description;
    /**
     * 值
     */
    private String value;
    /**
     * 值类型
     */
    private String valueType;
    /**
     * 层级
     */
    private String level;
    /**
     * 单位
     */
    private String unit;
    /**
     * 是否展示
     */
    private Boolean IsDisplay;

}
