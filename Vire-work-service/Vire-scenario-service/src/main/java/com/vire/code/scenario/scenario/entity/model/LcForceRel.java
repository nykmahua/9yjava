package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("LC_FORCE_REL")
public class LcForceRel {

    /**
     * 部队力量关系ID
     */
    @TableField(value = "ID")
    private Long id;

    /**
     * 部队装备ID
     */
    @TableField(value = "FORCE_ID")
    private Long forceId;

    /**
     * 人员实力ID
     */
    @TableField(value = "PERSONNEL_ID")
    private Long personnelId;

    /**
     * 驻地信息ID
     */
    @TableField(value = "LOCATION_ID")
    private Long locationId;



    public LcForceRel() {
    }

    public LcForceRel(Long id, Long forceId, Long personnelId, Long locationId) {
        this.id = id;
        this.forceId = forceId;
        this.personnelId = personnelId;
        this.locationId = locationId;
    }
}
