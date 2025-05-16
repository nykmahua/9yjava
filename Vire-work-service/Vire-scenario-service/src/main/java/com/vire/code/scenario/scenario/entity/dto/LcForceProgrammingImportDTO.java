package com.vire.code.scenario.scenario.entity.dto;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.vire.code.base.annotation.ExcelTitle;
import lombok.Data;

@Data
public class LcForceProgrammingImportDTO {

    @ExcelTitle(column = 0, name = "兵力编成ID")
    private Long forceId;

    @ExcelTitle(column = 1, name = "节点名称")
    private String forceName;

    @ExcelIgnore
    @ExcelTitle(column = 2, name = "兵力编成父ID")
    private Long parentId;

    @ExcelTitle(column = 2, name = "父级名称")
    private String parentName;

    @ExcelTitle(column = 3, name = "阵营")
    private String formation;

    @ExcelTitle(column = 4, name = "平台ID")
    private String platformId;

    @ExcelTitle(column = 5, name = "节点类型")
    private String type;

    @ExcelTitle(column = 6, name = "平台类型")
    private String platformType;

    @ExcelTitle(column = 7, name = "装备类型")
    private String platformName;

    @ExcelTitle(column = 8, name = "图片ID")
    private Long pictureId;

    @ExcelTitle(column = 9, name = "经度")
    private String lon;

    @ExcelTitle(column = 10, name = "纬度")
    private String lat;

    @ExcelTitle(column = 11, name = "高度")
    private String alt;

    @ExcelTitle(column = 12, name = "总数")
    private Integer platformNum;

    @ExcelTitle(column = 13, name = "3D模型名称")
    private String resource3dName;

    @ExcelTitle(column = 14, name = "3D模型资源")
    private String resource3d;

    @ExcelTitle(column = 15, name = "3D模型资源ID")
    private String resource3dId;

    @ExcelTitle(column = 16, name = "2D模型资源ID")
    private String imageId;

    @ExcelTitle(column = 17, name = "2D模型资源名称")
    private String imageName;

    @ExcelTitle(column = 18, name = "是否为基础设施")
    private String infrastructure;

    @ExcelTitle(column = 19, name = "装备类型名称")
    private String forceGenId;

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

    public String getInfrastructure() {
        return infrastructure;
    }

    public void setInfrastructure(String infrastructure) {
        this.infrastructure = infrastructure;
    }
}
