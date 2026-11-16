package com.vire.code.scenario.scenario.entity.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

@Data
public class UavAirportVO {
    private String id;
    private String name;
    private String nameEn;
    private String image;
    private String iataCode;
    private String terrainDirectory;
    private List<Point> points = new ArrayList<>();

    @Data
    public static class PlatformPosition {
        private Double longitude;
        private Double latitude;
        private Double altitude;
        private String altitudeReference;
        private Double heading;
    }

    @Data
    @EqualsAndHashCode(callSuper = true)
    public static class Point extends PlatformPosition {
        private String id;
        private Integer pointNo;
        private String name;
        private ImagePosition imagePosition;
        private PlatformPosition groundStation;
    }

    @Data
    public static class ImagePosition {
        private Double x;
        private Double y;
    }
}
