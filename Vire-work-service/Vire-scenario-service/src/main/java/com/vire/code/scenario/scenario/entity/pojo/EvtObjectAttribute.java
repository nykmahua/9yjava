package com.vire.code.scenario.scenario.entity.pojo;

import lombok.ToString;

@ToString
public class EvtObjectAttribute {
    private String type;
    private String side;
    private String sensor;
    private String trackId;
    //  Start_Time: 00:00:01.2 Update_Time: 00:00:01.2 Update_Count: 0 Quality: 0.5 Domain: air Type: P \

    private String start_time;
    private String update_time;
    private String update_Count;
    private String quality;
    private String domain;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getSide() {
        return side;
    }

    public void setSide(String side) {
        this.side = side;
    }

    public String getSensor() {
        return sensor;
    }

    public void setSensor(String sensor) {
        this.sensor = sensor;
    }

    public String getTrackId() {
        return trackId;
    }

    public void setTrackId(String trackId) {
        this.trackId = trackId;
    }

    public String getStart_time() {
        return start_time;
    }

    public void setStart_time(String start_time) {
        this.start_time = start_time;
    }

    public String getUpdate_time() {
        return update_time;
    }

    public void setUpdate_time(String update_time) {
        this.update_time = update_time;
    }

    public String getUpdate_Count() {
        return update_Count;
    }

    public void setUpdate_Count(String update_Count) {
        this.update_Count = update_Count;
    }

    public String getQuality() {
        return quality;
    }

    public void setQuality(String quality) {
        this.quality = quality;
    }

    public String getDomain() {
        return domain;
    }

    public void setDomain(String domain) {
        this.domain = domain;
    }
}

