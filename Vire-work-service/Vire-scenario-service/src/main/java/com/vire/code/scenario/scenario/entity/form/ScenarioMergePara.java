package com.vire.code.scenario.scenario.entity.form;

import lombok.Data;

import java.util.List;

@Data
public class ScenarioMergePara {

    private List<ScenarioMerge> scenarioMergeList;

    @Data
    public static class ScenarioMerge {

        private String scenarioEditId;

        private Long scenarioId;

        private String startUpFile;
    }

}
