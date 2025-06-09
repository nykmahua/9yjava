package com.vire.code.base.feign.entity.form.through;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * 通视计算表单
 *
 * @author vire
 * @date 2022/7/29 11:28
 */
public class VisibilityCalc {

    /**
     * 计算ID
     */
    private String calcID;

    /**
     * 兵力所在位置
     */
    private Posinfo posActor;
    /**
     * 计算半径[Km]
     */
    private Double calRadius;
    /**
     * 径向间隔 [°]
     */
    @JsonProperty("lon_interval")
    private Double lonInterval;
    /**
     * 纬向间隔 [°]
     */
    @JsonProperty("lat_interval")
    private Double latInterval;

    @JsonProperty("Terrainaltdata")
    private TerrainAlt terrainalt;

    /**
     * 高度类型，HRT_Sea=0; 相对海拔高度; HRT_Ground=1;相对地表高度
     */
    private Integer htType;

    /**
     * 通视计算的高度集合[至少一个]
     */
    private List<Double> arrHeight;

    public String getCalcID() {
        return calcID;
    }

    public void setCalcID(String calcID) {
        this.calcID = calcID;
    }

    public Posinfo getPosActor() {
        return posActor;
    }

    public void setPosActor(Posinfo posActor) {
        this.posActor = posActor;
    }

    public Double getCalRadius() {
        return calRadius;
    }

    public void setCalRadius(Double calRadius) {
        this.calRadius = calRadius;
    }

    public Double getLonInterval() {
        return lonInterval;
    }

    public void setLonInterval(Double lonInterval) {
        this.lonInterval = lonInterval;
    }

    public Double getLatInterval() {
        return latInterval;
    }

    public void setLatInterval(Double latInterval) {
        this.latInterval = latInterval;
    }

    public TerrainAlt getTerrainalt() {
        return terrainalt;
    }

    public void setTerrainalt(TerrainAlt terrainalt) {
        this.terrainalt = terrainalt;
    }

    public Integer getHtType() {
        return htType;
    }

    public void setHtType(Integer htType) {
        this.htType = htType;
    }

    public List<Double> getArrHeight() {
        return arrHeight;
    }

    public void setArrHeight(List<Double> arrHeight) {
        this.arrHeight = arrHeight;
    }
}
