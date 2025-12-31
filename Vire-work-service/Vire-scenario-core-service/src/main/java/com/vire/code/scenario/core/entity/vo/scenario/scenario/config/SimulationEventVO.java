package com.vire.code.scenario.core.entity.vo.scenario.scenario.config;

import lombok.Data;

import java.util.List;

@Data
public class SimulationEventVO {

    private String name;

    private String state;

    private List<EventState> items;

    private List<SimulationEventVO> children;


    @Data
    public static class EventState {

        private String name;

        private String state;
    }
}
