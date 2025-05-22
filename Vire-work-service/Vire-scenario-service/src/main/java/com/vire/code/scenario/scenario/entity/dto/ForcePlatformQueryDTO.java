package com.vire.code.scenario.scenario.entity.dto;

import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

public class ForcePlatformQueryDTO {

    private Long id;

    private Long forceId;

    private String forceName;

    private Long parentId;

    private String formation;

    private String platformId;

    private String type;

    private String platformType;

    private String platformName;

    private Long pictureId;

    private String lon;

    private String lat;

    private String alt;

    private Integer platformNum;

    private String resource3dName;

    private String resource3d;

    private String resource3dId;

    private String imageId;

    private String imageName;

    private String scenarioId;

    private String infrastructure;

    private String forceGenId;

    private List<ForcePlatformQueryDTO> children;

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

    public List<ForcePlatformQueryDTO> getChildren() {
        return children;
    }

    public void setChildren(List<ForcePlatformQueryDTO> children) {
        this.children = children;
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

    public void addChild(ForcePlatformQueryDTO child) {
        if (CollectionUtils.isEmpty(children)) {
            children = new ArrayList<>();
        }
        children.add(child);
    }
}
