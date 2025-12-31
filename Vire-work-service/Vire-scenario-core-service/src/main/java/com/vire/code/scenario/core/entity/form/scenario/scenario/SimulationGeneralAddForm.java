package com.vire.code.scenario.core.entity.form.scenario.scenario;

import lombok.Data;

import java.util.List;

@Data
public class SimulationGeneralAddForm {

    private Long scenarioId;

    private List<Event> paramList;

    @Data
    public static class Event {

        private String name;

        private String value;

    }
}
