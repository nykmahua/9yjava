package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

@Data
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
     * 战区方向
     */
    @TableField(value = "PARENT_NAME")
    private String parentName;

    public LcForceOrganization() {
    }

    public LcForceOrganization(Long forceId, String forceName, Long parentId, String forceArms, String theater, String parentName) {
        this.forceId = forceId;
        this.forceName = forceName;
        this.parentId = parentId;
        this.forceArms = forceArms;
        this.theater = theater;
        this.parentName = parentName;
    }
}
