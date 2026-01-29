package com.vire.code.asset.center.room3d.bean.vo;

import com.vire.code.asset.center.room3d.bean.AnalysisResult;

import lombok.Data;



@Data
public class TargetPointVo {
    private double longitude;
    private double latitude;
    private Double altitude;
    private String name;
    private AnalysisResult analysisResult;

    public TargetPointVo(double longitude, double latitude, Double altitude, String name) {
        this.longitude = longitude;
        this.latitude = latitude;
        this.altitude = altitude;
        this.name = name;
    }
}
