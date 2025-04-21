package com.vire.code.scenario.scenario.entity.form;


import java.io.Serializable;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotNull;

/**
 * <p>
 * 平台显示配置表 编辑表单对象
 * </p>
 *
 * @author vire
 * @since 2024-05-21 10:46:47
 */
@ApiModel(value = "平台显示配置表编辑表单对象", description = "平台显示配置表编辑表单")
public class PlatformShowSettingEditForm implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    @ApiModelProperty(value = "主键", required = false)
    private Long id;

    /**
     * 想定ID
     */
    @ApiModelProperty(value = "想定ID", required = false)
    @NotNull(message = "想定ID不能为空!")
    private Long scenarioId;

    /**
     * 作用类型
     */
    @ApiModelProperty(value = "作用类型", required = false)
    @NotNull(message = "作用类型不能为空!")
    private Integer type;

    /**
     * 平台ID
     */
    @ApiModelProperty(value = "平台ID", required = false)
    private Long platformId;

    /**
     * 显示平台标签
     */
    @ApiModelProperty(value = "显示平台标签", required = false)
    private Boolean showPlatformTag;

    /**
     * 显示距离环
     */
    @ApiModelProperty(value = "显示距离环", required = false)
    private Boolean showDistanceRing;

    /**
     * 显示标签
     */
    @ApiModelProperty(value = "显示标签", required = false)
    private Boolean showTag;

    /**
     * 显示实体坐标轴
     */
    @ApiModelProperty(value = "显示实体坐标轴", required = false)
    private Boolean showCoordinateAxis;

    /**
     * 显示速率
     */
    @ApiModelProperty(value = "显示速率", required = false)
    private Boolean showRate;

    /**
     * 显示大地最低点
     */
    @ApiModelProperty(value = "显示大地最低点", required = false)
    private Boolean showLowestPoint;

    /**
     * 显示太阳
     */
    @ApiModelProperty(value = "显示太阳", required = false)
    private Boolean showSun;

    /**
     * 显示月球
     */
    @ApiModelProperty(value = "显示月球", required = false)
    private Boolean showMoon;

    /**
     * 显示轨迹
     */
    @ApiModelProperty(value = "显示轨迹", required = false)
    private Boolean showTrack;

    public Long getScenarioId() {
        return scenarioId;
    }

    public void setScenarioId(Long scenarioId) {
        this.scenarioId = scenarioId;
    }

    public Long getId() {
        return id;
    }

    public PlatformShowSettingEditForm setId(Long id) {
        this.id = id;
        return this;
    }

    public Integer getType() {
        return type;
    }

    public PlatformShowSettingEditForm setType(Integer type) {
        this.type = type;
        return this;
    }

    public Long getPlatformId() {
        return platformId;
    }

    public PlatformShowSettingEditForm setPlatformId(Long platformId) {
        this.platformId = platformId;
        return this;
    }

    public Boolean getShowPlatformTag() {
        return showPlatformTag;
    }

    public PlatformShowSettingEditForm setShowPlatformTag(Boolean showPlatformTag) {
        this.showPlatformTag = showPlatformTag;
        return this;
    }

    public Boolean getShowDistanceRing() {
        return showDistanceRing;
    }

    public PlatformShowSettingEditForm setShowDistanceRing(Boolean showDistanceRing) {
        this.showDistanceRing = showDistanceRing;
        return this;
    }

    public Boolean getShowTag() {
        return showTag;
    }

    public PlatformShowSettingEditForm setShowTag(Boolean showTag) {
        this.showTag = showTag;
        return this;
    }

    public Boolean getShowCoordinateAxis() {
        return showCoordinateAxis;
    }

    public PlatformShowSettingEditForm setShowCoordinateAxis(Boolean showCoordinateAxis) {
        this.showCoordinateAxis = showCoordinateAxis;
        return this;
    }

    public Boolean getShowRate() {
        return showRate;
    }

    public PlatformShowSettingEditForm setShowRate(Boolean showRate) {
        this.showRate = showRate;
        return this;
    }

    public Boolean getShowLowestPoint() {
        return showLowestPoint;
    }

    public PlatformShowSettingEditForm setShowLowestPoint(Boolean showLowestPoint) {
        this.showLowestPoint = showLowestPoint;
        return this;
    }

    public Boolean getShowSun() {
        return showSun;
    }

    public PlatformShowSettingEditForm setShowSun(Boolean showSun) {
        this.showSun = showSun;
        return this;
    }

    public Boolean getShowMoon() {
        return showMoon;
    }

    public PlatformShowSettingEditForm setShowMoon(Boolean showMoon) {
        this.showMoon = showMoon;
        return this;
    }

    public Boolean getShowTrack() {
        return showTrack;
    }

    public PlatformShowSettingEditForm setShowTrack(Boolean showTrack) {
        this.showTrack = showTrack;
        return this;
    }

    @Override
    public String toString() {
        return "PlatformShowSetting{" +
            "id = " + id +
            ", type = " + type +
            ", platformId = " + platformId +
            ", showPlatformTag = " + showPlatformTag +
            ", showDistanceRing = " + showDistanceRing +
            ", showTag = " + showTag +
            ", showCoordinateAxis = " + showCoordinateAxis +
            ", showRate = " + showRate +
            ", showLowestPoint = " + showLowestPoint +
            ", showSun = " + showSun +
            ", showMoon = " + showMoon +
            ", showTrack = " + showTrack +
        "}";
    }
}
