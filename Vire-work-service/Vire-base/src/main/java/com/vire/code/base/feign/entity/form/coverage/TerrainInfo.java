package com.vire.code.base.feign.entity.form.coverage;

import java.util.List;

public class TerrainInfo {

    private Integer start_lon;
    private Integer start_lat;
    private Integer end_lon;
    private Integer end_lat;
    private Integer nRow;
    private Integer nCol;
    private Integer dPrecision;
    private List<Integer> areaPos;

    public Integer getStart_lon() {
        return start_lon;
    }

    public void setStart_lon(Integer start_lon) {
        this.start_lon = start_lon;
    }

    public Integer getStart_lat() {
        return start_lat;
    }

    public void setStart_lat(Integer start_lat) {
        this.start_lat = start_lat;
    }

    public Integer getEnd_lon() {
        return end_lon;
    }

    public void setEnd_lon(Integer end_lon) {
        this.end_lon = end_lon;
    }

    public Integer getEnd_lat() {
        return end_lat;
    }

    public void setEnd_lat(Integer end_lat) {
        this.end_lat = end_lat;
    }

    public Integer getnRow() {
        return nRow;
    }

    public void setnRow(Integer nRow) {
        this.nRow = nRow;
    }

    public Integer getnCol() {
        return nCol;
    }

    public void setnCol(Integer nCol) {
        this.nCol = nCol;
    }

    public Integer getdPrecision() {
        return dPrecision;
    }

    public void setdPrecision(Integer dPrecision) {
        this.dPrecision = dPrecision;
    }

    public List<Integer> getAreaPos() {
        return areaPos;
    }

    public void setAreaPos(List<Integer> areaPos) {
        this.areaPos = areaPos;
    }
}
