package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("LC_FORCE_ORGANIZATION")
public class LcForceOrganization {

    /**
     * 部队编制ID
     */
    @TableField(value = "FORCE_ID")
    private Long forceId;

    /**
     * 部队编制名称
     */
    @TableField(value = "FORCE_NAME")
    private String forceName;

    /**
     * 部队编制层级
     */
    @TableField(value = "FORCE_LEVEL")
    private String forceLevel;

    /**
     * 隶属上级单位
     */
    @TableField(value = "PARENT_ID")
    private Long parentId;

    /**
     * 军兵种
     */
    @TableField(value = "FORCE_ARMS")
    private String forceArms;

    /**
     * 战区方向
     */
    @TableField(value = "THEATER")
    private String theater;

    /**
     * 层级类型
     */
    @TableField(value = "TYPE")
    private String type;

    /**
     * 国别
     */
    @TableField(value = "COUNTRY")
    private String country;

    public LcForceOrganization() {
    }

    public LcForceOrganization(Long forceId, String forceName, Long parentId, String forceArms, String theater, String type, String country) {
        this.forceId = forceId;
        this.forceName = forceName;
        this.parentId = parentId;
        this.forceArms = forceArms;
        this.theater = theater;
        this.type = type;
        this.country = country;
    }
}
