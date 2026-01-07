package com.vire.code.scenario.module.entity.vo;

import lombok.Data;


@Data
public class ModelInfoVO {

    /**
     * 主键
     */
    private Long id;

    /**
     * 名称
     */
    private String name;

    /**
     * 模板
     */
    private String template;

    /**
     * 模板类型
     */
    private String type;

    /**
     * 类型ID
     */
    private Long typeId;

    private String modelTypeName;
}
