package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("LC_FORCE_LOCATION")
public class LcForceLocation {

    /**
     * 驻地信息ID
     */
    @TableField(value = "ID")
    private Long id;

    /**
     * 驻地名称
     */
    @TableField(value = "LOCATION_NAME")
    private String locationName;

    /**
     * 驻地位置
     */
    @TableField(value = "STATION_LOCATION")
    private String stationLocation;

    /**
     * 驻地类型
     */
    @TableField(value = "LOCATION_TYPE")
    private String locationType;
    /**
     * 驻地地址
     */
    @TableField(value = "LOCATION_ADDRESS")
    private String locationAddress;

}
