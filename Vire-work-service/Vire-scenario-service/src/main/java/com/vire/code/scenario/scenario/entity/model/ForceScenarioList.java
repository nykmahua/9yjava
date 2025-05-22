package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName(value = "SXD_FORCE_SCENARIO_LIST")
public class ForceScenarioList {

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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getForceId() {
        return forceId;
    }

    public void setForceId(Long forceId) {
        this.forceId = forceId;
    }

    public String getForceName() {
        return forceName;
    }

    public void setForceName(String forceName) {
        this.forceName = forceName;
    }

    public Long getParentId() {
        return parentId;
    }

    public void setParentId(Long parentId) {
        this.parentId = parentId;
    }

    public String getFormation() {
        return formation;
    }

    public void setFormation(String formation) {
        this.formation = formation;
    }

    public String getPlatformId() {
        return platformId;
    }

    public void setPlatformId(String platformId) {
        this.platformId = platformId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getPlatformType() {
        return platformType;
    }

    public void setPlatformType(String platformType) {
        this.platformType = platformType;
    }

    public String getPlatformName() {
        return platformName;
    }

    public void setPlatformName(String platformName) {
        this.platformName = platformName;
    }

    public Long getPictureId() {
        return pictureId;
    }

    public void setPictureId(Long pictureId) {
        this.pictureId = pictureId;
    }

    public String getLon() {
        return lon;
    }

    public void setLon(String lon) {
        this.lon = lon;
    }

    public String getLat() {
        return lat;
    }

    public void setLat(String lat) {
        this.lat = lat;
    }

    public String getAlt() {
        return alt;
    }

    public void setAlt(String alt) {
        this.alt = alt;
    }

    public Integer getPlatformNum() {
        return platformNum;
    }

    public void setPlatformNum(Integer platformNum) {
        this.platformNum = platformNum;
    }

    public String getResource3dName() {
        return resource3dName;
    }

    public void setResource3dName(String resource3dName) {
        this.resource3dName = resource3dName;
    }

    public String getResource3d() {
        return resource3d;
    }

    public void setResource3d(String resource3d) {
        this.resource3d = resource3d;
    }

    public String getResource3dId() {
        return resource3dId;
    }

    public void setResource3dId(String resource3dId) {
        this.resource3dId = resource3dId;
    }

    public String getImageId() {
        return imageId;
    }

    public void setImageId(String imageId) {
        this.imageId = imageId;
    }

    public String getImageName() {
        return imageName;
    }

    public void setImageName(String imageName) {
        this.imageName = imageName;
    }

    public String getScenarioId() {
        return scenarioId;
    }

    public void setScenarioId(String scenarioId) {
        this.scenarioId = scenarioId;
    }

    public String getInfrastructure() {
        return infrastructure;
    }

    public void setInfrastructure(String infrastructure) {
        this.infrastructure = infrastructure;
    }

    public String getForceGenId() {
        return forceGenId;
    }

    public void setForceGenId(String forceGenId) {
        this.forceGenId = forceGenId;
    }
}
