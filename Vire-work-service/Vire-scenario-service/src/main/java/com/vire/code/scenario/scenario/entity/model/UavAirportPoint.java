package com.vire.code.scenario.scenario.entity.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("SXD_UAV_AIRPORT_POINT")
public class UavAirportPoint {
    @TableId(type = IdType.INPUT)
    private String id;
    private String airportId;
    private Integer pointNo;
    private String name;
    private Double longitude;
    private Double latitude;
    private Double altitude;
    private String altitudeReference;
    private Double heading;
    private Double imageX;
    private Double imageY;
    private Double groundLongitude;
    private Double groundLatitude;
    private Double groundAltitude;
    private String groundAltitudeReference;
    private Double groundHeading;
}
