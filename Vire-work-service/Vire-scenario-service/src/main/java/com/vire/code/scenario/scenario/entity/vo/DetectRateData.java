package com.vire.code.scenario.scenario.entity.vo;

import com.vire.code.scenario.reviewer.utils.csv.Column;
import lombok.Data;

@Data
public class DetectRateData {
    @Column(value = "Time")
    private String time;
    @Column(value = "EventType")
    private String eventType;
    @Column(value = "TargetPlatforms")
    private String targetPlatforms;
    @Column(value = "Latitude")
    private String latitude;
    @Column(value = "Longitude")
    private String longitude;
    @Column(value = "Altitude")
    private String altitude;
}
