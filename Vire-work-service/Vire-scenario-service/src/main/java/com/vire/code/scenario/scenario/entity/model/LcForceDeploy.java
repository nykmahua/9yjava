package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

@Data
public class LcForceDeploy {

    /**
     * 部队力量部署ID
     */
    @TableField(value = "ID")
    private Long id;

    /**
     * 部队装备ID
     */
    @TableField(value = "FORCE_ID")
    private Long forceId;

    /**
     * 部队编制ID
     */
    @TableField(value = "EQUIPMENT_ID")
    private Long equipmentId;

    /**
     * 部队人员ID
     */
    @TableField(value = "PERSONNEL_ID")
    private Long personnelId;

    /**
     * 经度
     */
    @TableField(value = "LON")
    private String lon;

    /**
     * 纬度
     */
    @TableField(value = "LAT")
    private String lat;

    /**
     * 人数
     */
    @TableField(value = "PERSONNEL_NUM")
    private String personnelNum;

    /**
     * 装备数
     */
    @TableField(value = "EQUIPMENT_NUM")
    private String equipmentNum;

    public LcForceDeploy() {
    }

    public LcForceDeploy(Long id, Long forceId, Long equipmentId, Long personnelId, String lon, String lat, String personnelNum, String equipmentNum) {
        this.id = id;
        this.forceId = forceId;
        this.equipmentId = equipmentId;
        this.personnelId = personnelId;
        this.lon = lon;
        this.lat = lat;
        this.personnelNum = personnelNum;
        this.equipmentNum = equipmentNum;
    }
}
