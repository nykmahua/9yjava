package com.vire.code.scenario.scenario.utils.scenariobuilder;

import lombok.Data;

import java.util.List;

@Data
public class Route {
    private String name;
    private List<String> platforms;
    private List<Waypoint> waypoints;

    @Data
    public static class Waypoint {
        private String latitude;
        private String longitude;
        private String altitude;
        private String speed;
    }
}
