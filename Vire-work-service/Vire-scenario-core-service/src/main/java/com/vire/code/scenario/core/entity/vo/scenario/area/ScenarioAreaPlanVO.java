package com.vire.code.scenario.core.entity.vo.scenario.area;

import com.vire.code.scenario.core.entity.vo.scenario.Point;
import lombok.Data;

import java.util.List;

@Data
public class ScenarioAreaPlanVO {

    private boolean latLonCord;

    private Color fillColor;

    private Color lineColor;

    private String maximumAltitude;

    private String minimumAltitude;

    private List<Point> pointLists;

    private Point position;

    private Integer positionLat;

    private Integer positionLon;

    private String referencePlatform;

    private String zoneName;

    private String zoneType;

    @Data
    public static class Color {

        private String A;

        private String B;

        private String G;

        private String R;
    }
}
