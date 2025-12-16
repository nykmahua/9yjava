package com.vire.code.scenario.scenario.entity.form;

import lombok.Data;

import java.util.List;

@Data
public class SimpleSetScenarioPara {

    /**
     * 数据集id
     */
    private Long simpleSetId;

    /**
     * 分页页码
     */
    private Long current;

    /**
     * 分页大小
     */
    private Long size;

    /**
     * 想定集合
     */
    private List<ScenarioArray> scenarioList;

    @Data
    public static class ScenarioArray {
        private Long id;
        private String scenarioName;
    }
}
