package com.vire.code.scenario.core.entity.form.scenario.area;

import lombok.Data;

import java.util.List;

@Data
public class AreaPlanAddForm {

    private Long scenarioId;

    private String localPath;

    private String zoneName;

    private String zoneType;

    private String position_lon;

    private String position_lat;

    private String minimum_radius;

    private String maximum_radius;

    private String start_angle;

    private String stop_angle;

    private String lateral_axis;

    private String longitudinal_axis;

    private String minimum_altitude;

    private String maximum_altitude;

    private String heading;

    private String fill_color;

    private String line_color;

    private List<Point> pointLists;

    @Data
    public static class Point {

        private String longitude;

        private String latitude;


    }
}
