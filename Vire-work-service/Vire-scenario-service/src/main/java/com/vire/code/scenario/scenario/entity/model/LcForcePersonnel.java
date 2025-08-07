package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("LC_FORCE_PERSONNEL")
public class LcForcePersonnel {

    /**
     * 人员编制ID
     */
    @TableField(value = "ID")
    private Long id;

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

    public LcForcePersonnel(Long id, String personnelCount, String currentlyCount, String intelligenceCount) {
        this.id = id;
        this.personnelCount = personnelCount;
        this.currentlyCount = currentlyCount;
        this.intelligenceCount = intelligenceCount;
    }
}
