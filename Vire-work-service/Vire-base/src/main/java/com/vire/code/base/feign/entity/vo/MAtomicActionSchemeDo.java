package com.vire.code.base.feign.entity.vo;

import lombok.Data;

/**
 * 原子行为树方案表
 *
 * @author vire
 * @email vire
 * @date 2024-12-05 16:43:42
 */
@Data
public class MAtomicActionSchemeDo {

    /**
     * 主键
     */
    private Long id;

    /**
     * 来源id，复制的哪个id
     */
    private Long sourceId;
    /**
     * 名称
     */
    private String name;
    /**
     * 图类型
     */
    private String type;
    /**
     * 业务流程描述
     */
    private String desc;
    /**
     * 方案json
     */
    private String schemeJson;
    /**
     * 传入c++的json
     */
    private String actionJson;
    /**
     * 解析后的txt文件地址
     */
    private String fileUrl;
    /**
     * 是否可编辑，1：可，0：不可
     */
    private Integer isEdit;

    /**
     * 标签
     */
    private String label;

    private String bakContent;

    /**
     * 行为类型,用于区分是行为树、决策树等
     */
    private Integer schemeType;

}
