package com.vire.code.scenario.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum UnitTypeEnum {

    TIME("Time","seconds"),
    ANGLE("Angle","degrees"),
    RATIO("Ratio","absolute"),
    LENGTH("Length","meters"),
    FREQUENCY("Frequency","hz"),
    REAL("Real",""),
    POWER("Power","watts"),

    ;

    private final String valueType;

    private final String defaultUnit;
}
