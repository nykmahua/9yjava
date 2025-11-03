package com.vire.code.scenario.scenario.utils.scenariobuilder;

import lombok.Data;

import java.util.List;

@Data
public class Scenario {
    private String name;
    private String startTime;
    private String duration;
    private List<Platform> platforms;
    private List<Route> routes;
}
