package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

@Data
public class LcForcePersonnel {

    /**
     * 人员编制ID
     */
    @TableField(value = "ID")
    private Long id;

    /**
     * 部队编制ID
     */
    @TableField(value = "FORCE_ID")
    private Long forceId;

    /**
     * 编制人数
     */
    @TableField(value = "PERSONNEL_COUNT")
    private String personnelCount;

    /**
     * 实有人数
     */
    @TableField(value = "CURRENTLY_COUNT")
    private String currentlyCount;

    /**
     * 侦查情报业务人数
     */
    @TableField(value = "INTELLIGENCE_COUNT")
    private String intelligenceCount;

    public LcForcePersonnel() {
    }

    public LcForcePersonnel(Long id, Long forceId, String personnelCount, String currentlyCount, String intelligenceCount) {
        this.id = id;
        this.forceId = forceId;
        this.personnelCount = personnelCount;
        this.currentlyCount = currentlyCount;
        this.intelligenceCount = intelligenceCount;
    }
}
