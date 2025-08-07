package com.vire.code.scenario.scenario.entity.dto;

import lombok.Data;

@Data
public class LcForceOrgDTO {

    /**
     * 部队编制ID
     */
    private Long forceId;

    /**
     * 部队编制名称
     */
    private String forceName;

    /**
     * 部队编制层级
     */
    private String forceLevel;

    /**
     * 隶属上级单位
     */
    private Long parentId;

    /**
     * 军兵种
     */
    private String forceArms;

    /**
     * 战区方向
     */
    private String theater;

    /**
     * 层级类型
     */
    private String type;

    /**
     * 国别
     */
    private String country;

    /**
     * 驻地类型
     */
    private String locationType;
}
