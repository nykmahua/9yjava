package com.vire.code.evaluate.consts.enums;

import java.util.HashMap;
import java.util.Map;

public enum CsvItemMappingEnum {



    FIND_TARGET_NUM("findTargetNum", "发现目标数量"),

    TARGET_COUNT("targetCount", "目标总数量");

    private final String csvHeaderName;
    private final String itemName;

    CsvItemMappingEnum(String csvHeaderName, String itemName) {
        this.csvHeaderName = csvHeaderName;
        this.itemName = itemName;
    }

    public static Map<String, String> getHeaderItemMap() {
        Map<String, String> headerItemMap = new HashMap<>();
        for (CsvItemMappingEnum value : CsvItemMappingEnum.values()) {
            headerItemMap.put(value.itemName, value.csvHeaderName);
        }
        return headerItemMap;
    }

}
