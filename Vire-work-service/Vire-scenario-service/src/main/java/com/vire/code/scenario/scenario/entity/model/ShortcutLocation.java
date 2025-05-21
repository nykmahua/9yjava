package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("SHORTCUT_LOCATION")
public class ShortcutLocation {

    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField(value = "LOCATION_ID")
    private Long locationId;

    @TableField(value = "NAME")
    private String name;

    @TableField(value = "LON")
    private String lon;

    @TableField(value = "LAT")
    private String lat;

    @TableField(value = "ALT")
    private String alt;

    @TableField(value = "POSITION")
    private String position;
    @TableField(value = "PITCH")
    private String pitch;
    @TableField(value = "ROLL")
    private String roll;
    @TableField(value = "HEADING")
    private String heading;
    @TableField(value = "SHORTCUT_KEY")
    private String shortcutKey;
    
}
