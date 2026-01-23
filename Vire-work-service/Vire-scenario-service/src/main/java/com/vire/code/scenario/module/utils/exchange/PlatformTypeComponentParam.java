package com.vire.code.scenario.module.utils.exchange;

import lombok.Data;

import java.util.List;

@Data
public class PlatformTypeComponentParam {
    private Long id;
    private String name;
    private String value;
    private String defaultValue;
    private String valueType;
    private String unit;
    private List<String> candidateValues;
    private String description;
    private List<String> candidateUnits;
    private String displayName;
    private Long componentId;
    private String isEdit;
}
