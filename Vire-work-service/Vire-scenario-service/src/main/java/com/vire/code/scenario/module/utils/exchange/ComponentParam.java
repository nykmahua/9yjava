package com.vire.code.scenario.module.utils.exchange;

import lombok.Data;

import java.util.List;

@Data
public class ComponentParam {
    private Long id;
    private String name;
    private String displayName;
    private String value;
    private String defaultValue;
    private String valueType;
    private List<String> candidateValues;
    private String unit;
    private List<String> candidateUnits;
    private String description;
    private Long modelId;
}
