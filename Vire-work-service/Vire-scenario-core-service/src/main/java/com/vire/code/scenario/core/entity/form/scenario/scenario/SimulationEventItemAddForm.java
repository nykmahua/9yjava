package com.vire.code.scenario.core.entity.form.scenario.scenario;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class SimulationEventItemAddForm {

    @ApiModelProperty(value = "保存路径")
    private String filePath;

    @ApiModelProperty(value = "想定ID")
    private Long scenarioId;

    @ApiModelProperty(value = "保存参数")
    private List<Event> paraList;

    @Data
    public static class Event {

        private boolean isAdd;

        private String name;

        private String value;

    }
}
