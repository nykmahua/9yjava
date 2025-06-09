package com.vire.code.base.feign.entity.form.through;

import com.fasterxml.jackson.annotation.JsonProperty;

/** 计算区域的高层数据信息[必须有]
 * @author vire
 * @date 2022/7/29 11:37
 */
public class TerrainAlt {

    /**
     * 起始经度
     */
    @JsonProperty("start_lon")
    private Double startLon;
    /**
     * 起始纬度
     */
    @JsonProperty("start_lat")
    private Double startLat;
    /**
     * 终止经度
     */
    @JsonProperty("end_lon")
    private Double endLon;
    /**
     * 终止纬度
     */
    @JsonProperty("end_lat")
    private Double endLat;

    public Double getStartLon() {
        return startLon;
    }

    public void setStartLon(Double startLon) {
        this.startLon = startLon;
    }

    public Double getStartLat() {
        return startLat;
    }

    public void setStartLat(Double startLat) {
        this.startLat = startLat;
    }

    public Double getEndLon() {
        return endLon;
    }

    public void setEndLon(Double endLon) {
        this.endLon = endLon;
    }

    public Double getEndLat() {
        return endLat;
    }

    public void setEndLat(Double endLat) {
        this.endLat = endLat;
    }

}
