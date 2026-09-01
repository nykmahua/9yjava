package com.vire.code.evaluate.consts.enums;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class CsvItemMappingEnumTest {

    @Test
    void shouldUseScoreKeysFromCsvProtocol() {
        Assertions.assertEquals("RpmOverScore",
                CsvItemMappingEnum.getHeaderItemMap().get("发动机转速过高"));
        Assertions.assertEquals("DetectCountScore",
                CsvItemMappingEnum.getHeaderItemMap().get("目标发现率"));
        Assertions.assertEquals("HitCountScore",
                CsvItemMappingEnum.getHeaderItemMap().get("打击命中率"));
        Assertions.assertEquals("DamageScore",
                CsvItemMappingEnum.getHeaderItemMap().get("毁伤评分"));
    }

    @Test
    void shouldCompareCsvKeysIgnoringCaseAndWhitespace() {
        Assertions.assertEquals("detectcountscore",
                CsvItemMappingEnum.normalizeKey("  DetectCountScore "));
        Assertions.assertEquals("DetectCountScore",
                CsvItemMappingEnum.getCanonicalKey("DETECTCOUNTSCORE"));
    }
}
