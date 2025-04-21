package com.vire.code.scenario.scenario.entity.vo;

import com.vire.code.entity.vo.BaseQueryVo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * <p>
 * 平台显示配置表 VO 实体类
 * </p>
 *
 * @author vire
 * @since 2024-05-21 10:46:47
 */
@ApiModel(value = "平台显示配置表Vo对象", description = "平台显示配置表")
public class PlatformShowSettingVo extends BaseQueryVo {

    /**
     * 主键
     */
    @ApiModelProperty("主键")
    private Long id;

    /**
     * 作用类型
     */
    @ApiModelProperty("作用类型")
    private Integer type;

    /**
     * 平台ID
     */
    @ApiModelProperty("平台ID")
    private Long platformId;

    /**
     * 显示平台标签
     */
    @ApiModelProperty("显示平台标签")
    private Boolean showPlatformTag;

    /**
     * 显示距离环
     */
    @ApiModelProperty("显示距离环")
    private Boolean showDistanceRing;

    /**
     * 显示标签
     */
    @ApiModelProperty("显示标签")
    private Boolean showTag;

    /**
     * 显示实体坐标轴
     */
    @ApiModelProperty("显示实体坐标轴")
    private Boolean showCoordinateAxis;

    /**
     * 显示速率
     */
    @ApiModelProperty("显示速率")
    private Boolean showRate;

    /**
     * 显示大地最低点
     */
    @ApiModelProperty("显示大地最低点")
    private Boolean showLowestPoint;

    /**
     * 显示太阳
     */
    @ApiModelProperty("显示太阳")
    private Boolean showSun;

    /**
     * 显示月球
     */
    @ApiModelProperty("显示月球")
    private Boolean showMoon;

    /**
     * 显示轨迹
     */
    @ApiModelProperty("显示轨迹")
    private Boolean showTrack;

    /**
     * 阵营
     */
    @ApiModelProperty("阵营")
    private String side;

    public String getSide() {
        return side;
    }

    public void setSide(String side) {
        this.side = side;
    }

    public Long getId() {
        return id;
    }

    public PlatformShowSettingVo setId(Long id) {
        this.id = id;
        return this;
    }

    public Integer getType() {
        return type;
    }

    public PlatformShowSettingVo setType(Integer type) {
        this.type = type;
        return this;
    }

    public Long getPlatformId() {
        return platformId;
    }

    public PlatformShowSettingVo setPlatformId(Long platformId) {
        this.platformId = platformId;
        return this;
    }

    public Boolean getShowPlatformTag() {
        return showPlatformTag;
    }

    public PlatformShowSettingVo setShowPlatformTag(Boolean showPlatformTag) {
        this.showPlatformTag = showPlatformTag;
        return this;
    }

    public Boolean getShowDistanceRing() {
        return showDistanceRing;
    }

    public PlatformShowSettingVo setShowDistanceRing(Boolean showDistanceRing) {
        this.showDistanceRing = showDistanceRing;
        return this;
    }

    public Boolean getShowTag() {
        return showTag;
    }

    public PlatformShowSettingVo setShowTag(Boolean showTag) {
        this.showTag = showTag;
        return this;
    }

    public Boolean getShowCoordinateAxis() {
        return showCoordinateAxis;
    }

    public PlatformShowSettingVo setShowCoordinateAxis(Boolean showCoordinateAxis) {
        this.showCoordinateAxis = showCoordinateAxis;
        return this;
    }

    public Boolean getShowRate() {
        return showRate;
    }

    public PlatformShowSettingVo setShowRate(Boolean showRate) {
        this.showRate = showRate;
        return this;
    }

    public Boolean getShowLowestPoint() {
        return showLowestPoint;
    }

    public PlatformShowSettingVo setShowLowestPoint(Boolean showLowestPoint) {
        this.showLowestPoint = showLowestPoint;
        return this;
    }

    public Boolean getShowSun() {
        return showSun;
    }

    public PlatformShowSettingVo setShowSun(Boolean showSun) {
        this.showSun = showSun;
        return this;
    }

    public Boolean getShowMoon() {
        return showMoon;
    }

    public PlatformShowSettingVo setShowMoon(Boolean showMoon) {
        this.showMoon = showMoon;
        return this;
    }

    public Boolean getShowTrack() {
        return showTrack;
    }

    public PlatformShowSettingVo setShowTrack(Boolean showTrack) {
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
