package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName(value = "LC_SXD_FORCE_SCENARIO_LIST")
public class LcForceScenarioList {
    @TableId(value = "ID", type = IdType.AUTO)
    private Long id;

    @TableField(value = "FORCE_ID")
    private Long forceId;

    @TableField(value = "FORCE_NAME")
    private String forceName;

    @TableField(value = "PARENT_ID")
    private Long parentId;

    @TableField(value = "FORMATION")
    private String formation;

    @TableField(value = "PLATFORM_ID")
    private String platformId;

    @TableField(value = "TYPE")
    private String type;

    @TableField(value = "PLATFORM_TYPE")
    private String platformType;

    @TableField(value = "PLATFORM_NAME")
    private String platformName;

    @TableField(value = "PICTURE_ID")
    private Long pictureId;

    @TableField(value = "LON")
    private String lon;

    @TableField(value = "LAT")
    private String lat;

    @TableField(value = "ALT")
    private String alt;

    @TableField(value = "PLATFORM_NUM")
    private Integer platformNum;

    @TableField(value = "RESOURCE_3D_NAME")
    private String resource3dName;

    @TableField(value = "RESOURCE_3D")
    private String resource3d;

    @TableField(value = "RESOURCE_3D_ID")
    private String resource3dId;

    @TableField(value = "IMAGE_ID")
    private String imageId;

    @TableField(value = "IMAGE_NAME")
    private String imageName;

    @TableField(value = "SCENARIO_ID")
    private String scenarioId;

    @TableField(value = "INFRASTRUCTURE")
    private String infrastructure;

    @TableField(value = "FORCE_GEN_ID")
    private String forceGenId;

    @TableField(value = "ADDRESS")
    private String address;

}
