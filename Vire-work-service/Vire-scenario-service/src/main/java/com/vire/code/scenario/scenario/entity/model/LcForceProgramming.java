package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName(value = "LC_FORCE_PROGRAMMING")
public class LcForceProgramming {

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

    @TableField(value = "INFRASTRUCTURE")
    private String infrastructure;

    @TableField(value = "USER_ID")
    private Long userId;

    @TableField(value = "CREATE_TIME")
    private LocalDateTime createTime;

    @TableField(value = "UPDATE_TIME")
    private LocalDateTime updateTime;

    @TableField(value = "ADDRESS")
    private String address;

    @TableField(value = "SHAPE_JSON")
    private String shapeJson;

    @TableField(value = "CAMERA_INFO")
    private String cameraInfo;

}
