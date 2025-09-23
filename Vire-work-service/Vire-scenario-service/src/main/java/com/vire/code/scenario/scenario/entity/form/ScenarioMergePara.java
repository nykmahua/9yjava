package com.vire.code.scenario.scenario.entity.form;

import lombok.Data;

import java.util.List;

@Data
public class ScenarioMergePara {

    private Long groupId;

    private String scenarioName;

    private List<ScenarioMerge> scenarioMergeList;

    @Data
    public static class ScenarioMerge {
        private Long scenarioId;
    }

}
